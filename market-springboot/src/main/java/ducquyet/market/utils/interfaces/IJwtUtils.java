package ducquyet.market.utils.interfaces;

import io.jsonwebtoken.Claims;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Map;
import java.util.function.Function;

public interface IJwtUtils {
    void validate(String jwt);
    Claims extractToken(String jwt);
    <T> T extractClaims(Claims claims, Function<Claims,T> resolver);
    Object extractClaims(Claims claims,String key);
    String extractSubject(Claims claims);
    String extractSubject(String jwt);
    String generateToken(UserDetails userDetails);
    String generateToken(UserDetails userDetails, Map<String,Object> extraClaims);
}
