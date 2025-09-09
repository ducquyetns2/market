package ducquyet.market.utils;

import ducquyet.market.enumerable.AuthenticationProvider;
import ducquyet.market.exception.JwtNotValidException;
import ducquyet.market.model.OAuth2User;
import ducquyet.market.utils.implement.FacebookTokenVerifier;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class FacebookTokenVerifierTest {
    FacebookTokenVerifier facebookTokenVerifier;
    static MockWebServer mockWebServer;
    @BeforeAll
    static void startServer() throws IOException {
        mockWebServer=new MockWebServer();
         mockWebServer.start();
    }
    @AfterAll
    static void shutdownServer() throws IOException {
        mockWebServer.shutdown();
    }
    @BeforeEach
    void setUp() {
        WebClient webClient=WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .build();
        facebookTokenVerifier=new FacebookTokenVerifier(webClient);
        facebookTokenVerifier.setClientId("clientId");
        facebookTokenVerifier.setClientSecret("clientSecret");
    }
    @Test
    void testIsValid_validToken_shouldReturnTrue() {
        var mockJson= """
                {
                    "data": {
                        "is_valid": true
                    }
                }
                """;
        mockWebServer.enqueue(new MockResponse()
                        .setBody(mockJson)
                .addHeader(HttpHeaders.CONTENT_TYPE,"application/json"));
    boolean result= facebookTokenVerifier.isValid("token");
    assertTrue(result);
    }
    @Test
    void testIsValid_inValidToken_shouldReturnFalse() {
        var mockJson= """
                {
                    "data": {
                        "is_valid": false
                    }
                }
                """;
        mockWebServer.enqueue(new MockResponse()
                .setBody(mockJson)
                .addHeader(HttpHeaders.CONTENT_TYPE,"application/json"));
        boolean result= facebookTokenVerifier.isValid("token");
        assertFalse(result);
    }
    @Test
    void testIsValid_debugTokenDataIsNull_shouldReturnFalse() {
        mockWebServer.enqueue(new MockResponse()
                .addHeader(HttpHeaders.CONTENT_TYPE,"application/json"));
        boolean result= facebookTokenVerifier.isValid("token");
        assertFalse(result);
    }
    @Test
    void testVerify_inValidToken_shouldThrowException() {
        var mockJson= """
                {
                    "data": {
                        "is_valid": false
                    }
                }
                """;
        mockWebServer.enqueue(new MockResponse()
                .setBody(mockJson)
                .addHeader(HttpHeaders.CONTENT_TYPE,"application/json"));
        var exception=assertThrows(JwtNotValidException.class,() -> {
            facebookTokenVerifier.verify("invalid-token");
        });
        assertEquals("invalid-token" + " not valid",exception.getMessage());
    }
    @Test
    void testExtractAvatarUri_shouldReturnAvatarUri() {
        Map<String,Object> pictureData=Map.of(
                "data",
                Map.of("url","http://example.com/avatar.pgn")
        );
        String avatarUri= ReflectionTestUtils
                .invokeMethod(facebookTokenVerifier,"extractAvatarUri",pictureData);
        assertEquals("http://example.com/avatar.pgn",avatarUri);
    }
    @Test
    void testExtractAvatarUri_DataNotExist_shouldReturnNull() {
        Map<String,Object> pictureData=Map.of();
        String avatarUri= ReflectionTestUtils
                .invokeMethod(facebookTokenVerifier,"extractAvatarUri",pictureData);
        assertNull(avatarUri);
    }
    @Test
    void testExtractAvatarUri_urlNotExist_shouldReturnNull() {
        Map<String,Object> pictureData=Map.of(
                "data",Map.of()
        );
        String avatarUri= ReflectionTestUtils
                .invokeMethod(facebookTokenVerifier,"extractAvatarUri",pictureData);
        assertNull(avatarUri);
    }
    @Test
    void testVerify_emptyResponse_shouldThrowException() {
        var mockTokenData= """
                {
                    "data": {
                        "is_valid": true
                    }
                }
                """;
        mockWebServer.enqueue(new MockResponse()
                .setBody(mockTokenData)
                .addHeader(HttpHeaders.CONTENT_TYPE,"application/json"));
        mockWebServer.enqueue(new MockResponse()
                .addHeader(HttpHeaders.CONTENT_TYPE,"application/json"));
        var exception=assertThrows(JwtNotValidException.class,() -> {
            facebookTokenVerifier.verify("empty-token");
        });
        assertEquals("empty-token"+ " not valid",exception.getMessage());
    }
    @Test
    void testVerify_validToken_shouldReturnOAuth2User() {
        var mockTokenData= """
                {
                    "data": {
                        "is_valid": true
                    }
                }
                """;
        var mockUserInfo= """
                {
                    "name": "smith",
                    "email": "email.com",
                    "sub": "sub-123",
                    "picture": {
                        "data": {
                            "url": "http://example.com"
                        }
                    }
                }
                """;
        mockWebServer.enqueue(new MockResponse()
                .addHeader(HttpHeaders.CONTENT_TYPE,"application/json")
                .setBody(mockTokenData));
        mockWebServer.enqueue(new MockResponse()
                .addHeader(HttpHeaders.CONTENT_TYPE,"application/json")
                .setBody(mockUserInfo));
        OAuth2User oAuth2User=facebookTokenVerifier.verify("valid-token");
        assertEquals("smith",oAuth2User.getName());
        assertEquals("email.com",oAuth2User.getEmail());
        assertEquals(AuthenticationProvider.FACEBOOK.name() + "-" + "sub-123"
                ,oAuth2User.getProviderId());
        assertEquals(AuthenticationProvider.FACEBOOK,oAuth2User.getProvider());
        assertEquals("http://example.com",oAuth2User.getAvatarUri());

    }
}
