package ducquyet.market.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import ducquyet.market.dto.response.ErrorResponse;
import ducquyet.market.exception.JwtNotValidException;
import ducquyet.market.model.CustomUserDetails;
import ducquyet.market.utils.interfaces.IJwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.io.IOException;
import java.util.Collections;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JwtAuthenticationFilterTest {
    @Mock
    UserDetailsService userDetailsService;
    @Mock
    IJwtUtils jwtUtils;
    @Mock
    FilterChain filterChain;
    @InjectMocks
    JwtAuthenticationFilter authenticationFilter;
    MockHttpServletRequest request;
    MockHttpServletResponse response;
    ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        SecurityContextHolder.getContext().setAuthentication(null);
    }

    @Test
    void test_filter_with_no_jwt() throws ServletException, IOException {
        // do
        authenticationFilter.doFilterInternal(request, response, filterChain);
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        // assert
        assertNull(authentication);
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void test_filter_with_invalid_jwt() throws ServletException, IOException {
        // init
        var invalidJwt = "jwt.invalid";
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + invalidJwt);
        doThrow(new JwtNotValidException("jwt not valid or expired")).when(jwtUtils).validate(invalidJwt);
        // do
        authenticationFilter.doFilterInternal(request, response, filterChain);
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        var errorResponse = objectMapper.readValue(response.getContentAsString(), ErrorResponse.class);
        // assert
        assertNull(authentication);
        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        assertEquals("jwt not valid or expired", errorResponse.getMessage());
        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    void test_filter_with_valid_jwt() throws ServletException, IOException {
        // init
        var validJwt = "jwt.valid";
        var email = "email.com";
        var userDetails = CustomUserDetails.builder()
                .email(email)
                .roles(Collections.emptySet())
                .build();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + validJwt);
        doNothing().when(jwtUtils).validate(validJwt);
        when(jwtUtils.extractSubject(validJwt)).thenReturn(email);
        when(userDetailsService.loadUserByUsername(email)).thenReturn(userDetails);
        // do
        authenticationFilter.doFilterInternal(request, response, filterChain);
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        // assert
        verify(filterChain, times(1)).doFilter(request, response);
        assertNotNull(authentication);
        assertEquals(email, authentication.getName());
    }
}
