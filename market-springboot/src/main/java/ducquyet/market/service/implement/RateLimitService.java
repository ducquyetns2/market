package ducquyet.market.service.implement;

import ducquyet.market.service.interfaces.IRateLimitService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RateLimitService implements IRateLimitService {
    private static final String PREFIX_KEY="rate_limit:";
    private static final int MAX_REQUEST=10;
    private static final int DURATION_TIME=10;
    private final RedisTemplate<String,Object> redisTemplate;
    @Override
    public boolean isAllowed(String ip) {
        Object requestTimes=redisTemplate.opsForValue().get(PREFIX_KEY + ip);
        return requestTimes == null || (Integer) requestTimes <= MAX_REQUEST;
    }

    @Override
    public void increaseRequestTimes(String ip) {
        String key=PREFIX_KEY + ip;
        Long requestTimes=redisTemplate.opsForValue().increment(key);
        if(requestTimes != null && requestTimes ==1 ) {
            redisTemplate.expire(key, Duration.ofMinutes(DURATION_TIME));
        }
    }
}
