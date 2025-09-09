package ducquyet.market.utils;

import ducquyet.market.enumerable.AuthenticationProvider;
import ducquyet.market.exception.JwtNotValidException;
import ducquyet.market.model.OAuth2User;
import ducquyet.market.utils.implement.GoogleTokenVerifier;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class GoogleTokenVerifierTest {
    GoogleTokenVerifier googleTokenVerifier;
    static MockWebServer mockWebServer;

    @BeforeAll
    static void startServer() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
    }

    @AfterAll
    static void shutdownServer() throws IOException {
        mockWebServer.shutdown();
    }

    @BeforeEach
    void setUp() {
        WebClient webClient = WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .build();
        googleTokenVerifier = new GoogleTokenVerifier(webClient);
        googleTokenVerifier.setClientId("client-id");
        googleTokenVerifier.setClientSecret("client-secret");
    }

    @Test
    void testVerify_validToken_shouldReturnOAuth2User() {
        var mockJson = """
                {
                    "sub": "123456",
                    "name": "smith",
                    "picture": "http://example.com/avatar.pgn",
                    "email": "email.com",
                    "aud": "client-id"
                }
                """;
        mockWebServer.enqueue(new MockResponse()
                .setBody(mockJson)
                .addHeader(HttpHeaders.CONTENT_TYPE, "application/json"));
        OAuth2User oAuth2User=googleTokenVerifier.verify("valid-token");
        assertEquals(AuthenticationProvider.GOOGLE,oAuth2User.getProvider());
        assertEquals("GOOGLE-123456",oAuth2User.getProviderId());
        assertEquals("email.com",oAuth2User.getEmail());
    }
    @Test
    void testVerify_invalidAudience_shouldThrowException() {
        var mockJson= """
                {
                    "sub": "123456",
                    "aud": "wrong-client-id"
                }
                """;
        mockWebServer.enqueue(new MockResponse()
                        .setBody(mockJson)
                .addHeader(HttpHeaders.CONTENT_TYPE,"application/json"));
        var exception=assertThrows(JwtNotValidException.class,() -> {
            googleTokenVerifier.verify("invalid-token");
        });
        assertEquals("invalid-token"+ " not valid",exception.getMessage());
    }
    @Test
    void testVerify_nullResponse_shouldThrowException() {
        mockWebServer.enqueue(new MockResponse()
                .addHeader(HttpHeaders.CONTENT_TYPE,"application/json"));
        var exception=assertThrows(JwtNotValidException.class,() -> {
            googleTokenVerifier.verify("invalid-token");
        });
        assertEquals("invalid-token"+ " not valid",exception.getMessage());
    }
}
