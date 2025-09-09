package ducquyet.market.security;

import ducquyet.market.mapper.UserMapper;
import ducquyet.market.entity.User;
import ducquyet.market.model.CustomUserDetails;
import ducquyet.market.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImp implements UserDetailsService {
    private final UserRepository userRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    @Value("${spring.cache.redis.time-to-live}")
    private Long TIME_TO_LIVE;

    @Override
    public UserDetails loadUserByUsername(String email) {
        CustomUserDetails userDetails = getUser(email);
        if(userDetails.getPassword() == null) {
            String providers=userDetails.getProviders().stream()
                    .collect(Collectors.joining(",","[","]"));
            throw new BadCredentialsException("Email has been linked with: "+ providers
                    + ". Please use these way to login");
        }
        return userDetails;
    }
    private CustomUserDetails getUser(String email) {
        CustomUserDetails userDetails = getUserFromRedis(email);
        if (userDetails == null) {
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException(email + " not found"));
            userDetails = UserMapper.mapToCustomUserDetails(user);
            saveUserToRedis(userDetails);
        }
        return userDetails;
    }

    private CustomUserDetails getUserFromRedis(String email) {
        return (CustomUserDetails) redisTemplate.opsForValue().get(email);
    }

    private void saveUserToRedis(CustomUserDetails userDetails) {
        redisTemplate.opsForValue().set(userDetails.getEmail(), userDetails, Duration.ofMillis(TIME_TO_LIVE));
    }
}
