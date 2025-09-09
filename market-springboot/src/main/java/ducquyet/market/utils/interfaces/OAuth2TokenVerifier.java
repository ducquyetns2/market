package ducquyet.market.utils.interfaces;

import ducquyet.market.model.OAuth2User;

import java.util.Map;

public interface OAuth2TokenVerifier {
    OAuth2User verify(String token);
    OAuth2User mapToOAuth2User(Map<String,Object> userinfo);
}
