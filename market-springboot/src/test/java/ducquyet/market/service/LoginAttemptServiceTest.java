package ducquyet.market.service;

import ducquyet.market.service.implement.LoginAttemptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoginAttemptServiceTest {
    @InjectMocks
    LoginAttemptService loginAttemptService;
    @Mock
    StringRedisTemplate redisTemplate;
    final String email="email";
    final String key="login_attempt:"+ email;
    @Mock
    ValueOperations<String,String> operations;
    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(operations);
    }
    @Test
    void testLoginSuccess_shouldDeleteKey() {
        loginAttemptService.loginSucceeded(email);
        verify(redisTemplate,times(1)).delete(key);
    }
    @Test
    void testLoginFailed_shouldIncreaseKey_whenNotFirstTime_doesNotSetExpiry() {
        when(operations.increment(key)).thenReturn(3L);
        loginAttemptService.loginFailed(email);
        verify(redisTemplate,never()).expire(eq(key),any());
    }
    @Test
    void testLoginFailed_shouldIncreaseKey_whenFirstTime_SetExpiry() {
        when(operations.increment(key)).thenReturn(1L);
        loginAttemptService.loginFailed(email);
        verify(redisTemplate,times(1)).expire(eq(key),any());
    }
    @Test
    void testIsBlock_shouldReturnFalse_whenEmailNotReachLimit() {
        when(operations.get(anyString())).thenReturn("2");
        boolean result=loginAttemptService.isBlocked(email);
        assertFalse(result);
    }
    @Test
    void testIsBlock_shouldReturnTrue_whenEmailReachLimit() {
        when(operations.get(anyString())).thenReturn("6");
        boolean result=loginAttemptService.isBlocked(email);
        assertTrue(result);
    }
}
