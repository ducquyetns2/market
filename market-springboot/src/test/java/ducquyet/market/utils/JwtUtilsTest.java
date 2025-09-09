package ducquyet.market.utils;

import ducquyet.market.enumerable.AuthenticationProvider;
import ducquyet.market.model.CustomUserDetails;
import ducquyet.market.utils.implement.JwtUtils;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.notNull;

@ExtendWith(MockitoExtension.class)
public class JwtUtilsTest {
    @InjectMocks
    private JwtUtils jwtUtils;
    private UserDetails userDetails;
    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtUtils,"EXPIRATION_TIME",1800000);
        userDetails=CustomUserDetails.builder()
                .email("ducquyetns2@gmail.com")
                .password("ducquyet")
                .roles(Set.of(AuthenticationProvider.LOCAl.name()))
                .build();
    }
    @Test
    void test_generate_token_with_no_extraClaims() {
        String jwt=jwtUtils.generateToken(userDetails);
        // assert
        assertNotNull(jwt);
    }
    @SuppressWarnings("unchecked")
    @Test
    void test_extract_token_with_extraClaims() {
        // init
        Map<String,Object> extraClaims=new HashMap<>();
        extraClaims.put("key","value");
        // do
        String jwt=jwtUtils.generateToken(userDetails,extraClaims);
        Claims claims=jwtUtils.extractToken(jwt);
        String email=jwtUtils.extractSubject(jwt);
        Date expirationTime=jwtUtils.extractClaims(claims,Claims::getExpiration);
        String value=(String) jwtUtils.extractClaims(claims,"key");
        ArrayList<String> roles=(ArrayList<String>) jwtUtils.extractClaims(claims,"roles");
        // assert
        assertNotNull(jwt);
        assertEquals("ducquyetns2@gmail.com",email);
        assertTrue(expirationTime.after(new Date()));
        assertEquals("value",value);
        assertEquals(roles, List.of(AuthenticationProvider.LOCAl.name()));
    }
}
