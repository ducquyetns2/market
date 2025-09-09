package ducquyet.market.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import ducquyet.market.dto.response.ErrorResponse;
import ducquyet.market.exception.TooManyRequestException;
import ducquyet.market.service.interfaces.IRateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Order(1)
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {
    private final IRateLimitService rateLimitService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        String ipAddress = request.getRemoteAddr();
        try {
            if (!rateLimitService.isAllowed(ipAddress)) {
                throw new TooManyRequestException("requests had sent too, please try again");
            }
            rateLimitService.increaseRequestTimes(ipAddress);
            filterChain.doFilter(request, response);
        } catch (TooManyRequestException exception) {
            ErrorResponse errorResponse = ErrorResponse.builder()
                    .businessDescription(HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase())
                    .message(exception.getMessage())
                    .build();
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
            log.error(exception.getMessage());
        }
    }
}
