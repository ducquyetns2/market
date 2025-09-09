package ducquyet.market.utils.implement;

import ducquyet.market.utils.interfaces.IJwtUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class JwtUtils implements IJwtUtils {
    private static final SecretKey secretKey= Jwts.SIG.HS256.key().build();
    @Value("${variables.security.jwt.expiration-time}")
    private long EXPIRATION_TIME;
    @Override
    public void validate(String jwt) {
        Jwts.parser().verifyWith(secretKey)
                .build()
                .parseSignedClaims(jwt);
    }

    @Override
    public Claims extractToken(String jwt) {
        return Jwts.parser().verifyWith(secretKey)
                .build().parseSignedClaims(jwt).getPayload();
    }

    @Override
    public <T> T extractClaims(Claims claims, Function<Claims,T> resolver) {
        return resolver.apply(claims);
    }

    @Override
    public Object extractClaims(Claims claims, String key) {
        return claims.get(key);
    }
    @Override
    public String extractSubject(Claims claims) {
        return extractClaims(claims,Claims::getSubject);
    }

    @Override
    public String extractSubject(String jwt) {
        Claims claims=extractToken(jwt);
        return extractSubject(claims);
    }

    @Override
    public String generateToken(UserDetails userDetails) {
        Map<String,Object> extraClaims=new HashMap<>();
        return generateToken(userDetails,extraClaims);
    }

    @Override
    public String generateToken(UserDetails userDetails, Map<String, Object> extraClaims) {
        // set time-to-live
        Date expirationDate=new Date(System.currentTimeMillis() + this.EXPIRATION_TIME);
        // set roles for token
        Set<String> roles=userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        return Jwts.builder().signWith(secretKey)
                .claims(extraClaims)
                .expiration(expirationDate)
                .subject(userDetails.getUsername())
                .claim("roles",roles)
                .compact();
    }
}
