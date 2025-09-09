package ducquyet.market.filter;

import ducquyet.market.exception.TooManyRequestException;
import ducquyet.market.service.implement.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RateLimitFilterTest {
    @InjectMocks
    RateLimitFilter rateLimitFilter;
    @Mock
    RateLimitService rateLimitService;
    MockHttpServletRequest request;
    MockHttpServletResponse response;
    String ipAddress="127.0.0.1";
    @Mock
    FilterChain filterChain;
    @BeforeEach()
    void setUp() {
        request=new MockHttpServletRequest();
        response=new MockHttpServletResponse();
    }
    @Test
    void test_request_allowed() throws ServletException, IOException {
        // init
        request.setRemoteAddr(ipAddress);
        when(rateLimitService.isAllowed(ipAddress)).thenReturn(true);
        // do
        rateLimitFilter.doFilterInternal(request,response,filterChain);
        //
        verify(rateLimitService,times(1)).increaseRequestTimes(ipAddress);
        verify(filterChain,times(1)).doFilter(request,response);
    }
    @Test
    void test_request_not_allowed() throws ServletException, IOException {
        // init
        request.setRemoteAddr(ipAddress);
        when(rateLimitService.isAllowed(ipAddress)).thenReturn(false);
        // do
        Assertions.assertThrows(TooManyRequestException.class,() -> {
            rateLimitFilter.doFilterInternal(request,response,filterChain);
        });
        verify(rateLimitService,never()).increaseRequestTimes(ipAddress);
        verify(filterChain,never()).doFilter(request,response);

    }
}
