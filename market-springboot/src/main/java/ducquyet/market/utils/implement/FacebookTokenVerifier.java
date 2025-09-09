package ducquyet.market.utils.implement;

import ducquyet.market.enumerable.AuthenticationProvider;
import ducquyet.market.exception.JwtNotValidException;
import ducquyet.market.model.OAuth2User;
import ducquyet.market.utils.interfaces.OAuth2TokenVerifier;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;
import java.util.Optional;

import lombok.Setter;
import lombok.Getter;
import reactor.core.publisher.Mono;

@Component
@Getter
@Setter
@ConfigurationProperties("spring.security.oauth2.client.registration.facebook")
public class FacebookTokenVerifier implements OAuth2TokenVerifier {
    private String clientId;
    private String clientSecret;
    private final WebClient facebookWebClient;
    private static final String PROFILE_FIELDS = "id,name,email,picture";
    private static final String ME_ENDPOINT = "me";
    private static final String DEBUG_TOKEN_ENDPOINT = "/debug_token";

    public FacebookTokenVerifier(@Qualifier("facebookWebClient") WebClient facebookWebClient) {
        this.facebookWebClient = facebookWebClient;
    }

    @Override
    public OAuth2User verify(String token) {
        if (!isValid(token)) {
            throw new JwtNotValidException(token + " not valid");
        }
        Map<String, Object> userInfo = facebookWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(ME_ENDPOINT)
                        .queryParam("fields", PROFILE_FIELDS)
                        .queryParam("access_token", token)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
                })
                .blockOptional()
                .orElseThrow(() -> new JwtNotValidException(token + " not valid"));
        return mapToOAuth2User(userInfo);
    }

    public boolean isValid(String token) {
        return Optional.ofNullable(fetchDebugTokenData(token))
                .map(data -> (boolean) data.getOrDefault("is_valid", false))
                .orElse(false);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchDebugTokenData(String token) {
        try {
            Map<String, Object> response = facebookWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(DEBUG_TOKEN_ENDPOINT)
                            .queryParam("input_token", token)
                            .queryParam("access_token", clientId + "|" + clientSecret)
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
                    })
                    .block();
            return response == null ? null : (Map<String, Object>) response.get("data");
        } catch (Exception exception) {
            return null;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public OAuth2User mapToOAuth2User(Map<String, Object> userInfo) {
        if (userInfo == null) return new OAuth2User();
        String avatarUri = extractAvatarUri((Map<String, Object>) userInfo.get("picture"));
        return OAuth2User.builder()
                .name((String) userInfo.get("name"))
                .email((String) userInfo.get("email"))
                .providerId(AuthenticationProvider.FACEBOOK + "-" + userInfo.get("sub"))
                .provider(AuthenticationProvider.FACEBOOK)
                .avatarUri(avatarUri)
                .build();
    }

    @SuppressWarnings("unchecked")
    private String extractAvatarUri(Map<String, Object> picture) {
        return Optional.ofNullable(picture)
                .map(pic -> pic.get("data"))
                .filter(data -> data instanceof Map)
                .map(data -> (String) ((Map<String, Object>) data).get("url"))
                .orElse(null);

    }
}
