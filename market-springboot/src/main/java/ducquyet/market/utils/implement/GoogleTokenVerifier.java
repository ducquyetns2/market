package ducquyet.market.utils.implement;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import ducquyet.market.enumerable.AuthenticationProvider;
import ducquyet.market.exception.JwtNotValidException;
import ducquyet.market.model.OAuth2User;
import ducquyet.market.utils.interfaces.OAuth2TokenVerifier;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

import lombok.Setter;
import lombok.Getter;
import reactor.core.publisher.Mono;

@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "spring.security.oauth2.client.registration.google")
public class GoogleTokenVerifier implements OAuth2TokenVerifier {
    private String clientId;
    private String clientSecret;
    private final WebClient googleWebClient;
    private static final String TOKEN_ENDPOINT = "/token";
    private static final String TOKEN_INFO_ENDPOINT = "/oauth2/v3/tokeninfo";

    public GoogleTokenVerifier(@Qualifier("googleWebClient") WebClient googleWebClient) {
        this.googleWebClient = googleWebClient;
    }

    public OAuth2User verify1(String token) {
        try {
            Map<String, Object> userInfo = googleWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(TOKEN_INFO_ENDPOINT)
                            .queryParam("id_token", token)
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
                    })
                    .block();
            if (userInfo == null || !isTokenIssuedByGoogle(userInfo)) {
                throw new JwtNotValidException(token + " not valid");
            }
            return mapToOAuth2User(userInfo);
        } catch (Exception exception) {
            throw new JwtNotValidException(token + " not valid");
        }
    }

    @Override
    public OAuth2User verify(String token) {
        Map<String, Object> userInfo = googleWebClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path(TOKEN_ENDPOINT)
                        .build())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("code",token)
                        .with("client_id",clientId)
                        .with("client_secret",clientSecret)
                        .with("redirect_uri","postmessage")
                        .with("grant_type","authorization_code"))
                .retrieve()
                .bodyToMono(GoogleTokenResponse.class)
                .flatMap(res -> verifyIdToken(res.getIdToken()));
    }

    private Mono<String> verifyIdToken(String idToken) {
        try {
            GoogleIdTokenVerifier verifier=new GoogleIdTokenVerifier.Builder(
              new NetHttpTransport(), JacksonFactory.getDefaultInstance()
            );
        } catch(Exception e) {
            return Mono.error(e);
        }
    }
    private boolean isTokenIssuedByGoogle(Map<String, Object> userInfo) {
        Object aud = userInfo.get("aud");
        return aud != null && aud.toString().equals(clientId);
    }

    @Override
    public OAuth2User mapToOAuth2User(Map<String, Object> userInfo) {
        if (userInfo == null) return new OAuth2User();
        return OAuth2User.builder()
                .provider(AuthenticationProvider.GOOGLE)
                .providerId(AuthenticationProvider.GOOGLE.name() + "-" + userInfo.get("sub"))
                .name((String) userInfo.get("name"))
                .avatarUri((String) userInfo.get("picture"))
                .email((String) userInfo.get("email"))
                .build();
    }
}
