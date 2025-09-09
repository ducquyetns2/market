package ducquyet.market.service.implement;

import ducquyet.market.service.interfaces.ILoginAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class LoginAttemptService implements ILoginAttemptService {
    private final StringRedisTemplate redisTemplate;
    private static final String PREFIX_KEY = "login_attempt:";
    private static final int MAX_ATTEMPTS = 5;
    private static final Duration DURATION_TIME = Duration.ofMinutes(15);

    @Override
    public void loginSucceeded(String email) {
        redisTemplate.delete(buildKey(email));
    }

    @Override
    public void loginFailed(String email) {
        String key=buildKey(email);
        Long attempts = redisTemplate.opsForValue().increment(key);
        if (attempts != null && attempts == 1) {
            redisTemplate.expire(key, DURATION_TIME);
        }
    }

    @Override
    public boolean isBlocked(String email) {
        String attempts=redisTemplate.opsForValue().get(buildKey(email));
        return attempts != null && Integer.parseInt(attempts) >= MAX_ATTEMPTS;
    }
    private String buildKey(String email) {
        return PREFIX_KEY + email;
    }
}
