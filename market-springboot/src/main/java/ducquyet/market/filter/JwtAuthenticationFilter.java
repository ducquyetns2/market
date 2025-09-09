package ducquyet.market.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import ducquyet.market.dto.response.ErrorResponse;
import ducquyet.market.exception.JwtNotValidException;
import ducquyet.market.utils.interfaces.IJwtUtils;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final UserDetailsService userDetailsService;
    private final IJwtUtils jwtUtils;
    private static final List<String> EXCLUDED_PREFIX=List.of("/public/","/auth/");
    @Override
    public void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        if (isExcludedPrefix(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (token != null) {
            try {
                String jwt = parseJwtToken(token);
                jwtUtils.validate(jwt);
//                Claims claims = jwtUtils.extractToken(jwt);
                String username = jwtUtils.extractSubject(jwt);
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                var authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                System.out.println("success");
            } catch (JwtNotValidException | JwtException e) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                        .businessDescription(HttpStatus.UNAUTHORIZED.getReasonPhrase())
                        .message("jwt not valid or expired")
                        .build();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
                return;
            } catch (Exception e) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                        .businessDescription(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                        .message("Server Error")
                        .build();
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
                log.error(e.getMessage());
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private String parseJwtToken(String token) {
        return Optional.of(token)
                .filter(jwt -> jwt.startsWith("Bearer "))
                .map(jwt -> jwt.substring(7))
                .orElseThrow(() -> new JwtNotValidException("jwt not valid"));
    }
    private boolean isExcludedPrefix(HttpServletRequest request) {
        String servletPath=request.getServletPath();
        return  EXCLUDED_PREFIX.stream().anyMatch(servletPath::startsWith);
    }
}
