package ducquyet.market.service;

import ducquyet.market.service.implement.RateLimitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RateLimitServiceTest {
    final String PREFIX_KEY="rate_limit:";
    final String ipAddress="127.0.0.1";
    final String KEY=PREFIX_KEY + ipAddress;
    @InjectMocks
    RateLimitService rateLimitService;
    @Mock
    RedisTemplate<String,Object> redisTemplate;
    @Mock
    ValueOperations<String,Object> valueOperations;
    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }
    @Test
    void test_is_Allowed_when_first_request() {
        when(valueOperations.get(KEY)).thenReturn(null);
        boolean result=rateLimitService.isAllowed(ipAddress);
        assertTrue(result);
    }
    @Test
    void test_is_Allowed_when_request_times_less() {
        when(valueOperations.get(KEY)).thenReturn(3);
        boolean result=rateLimitService.isAllowed(ipAddress);
        assertTrue(result);
    }
    @Test
    void test_not_Allowed_when_request_too_many() {
        when(valueOperations.get(KEY)).thenReturn(12);
        boolean result=rateLimitService.isAllowed(ipAddress);
        assertFalse(result);
    }
    @Test
    void test_increase_request_times_when_notFirstTimes_then_notSetExpiration() {
        when(valueOperations.increment(KEY)).thenReturn(12L);
        rateLimitService.increaseRequestTimes(ipAddress);
        verify(redisTemplate,never()).expire(eq(KEY),any());
    }
    @Test
    void test_increase_request_times_when_FirstTimes_then_SetExpiration() {
        when(valueOperations.increment(KEY)).thenReturn(1L);
        rateLimitService.increaseRequestTimes(ipAddress);
        verify(redisTemplate).expire(eq(KEY),any());
    }
}
