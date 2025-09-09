package ducquyet.market.mapper;

import ducquyet.market.entity.User;
import ducquyet.market.entity.UserOAuth;
import ducquyet.market.model.OAuth2User;

public class OAuth2UserMapper {
    public static User mapToUser(OAuth2User oAuth2User) {
        return User.builder()
                .email(oAuth2User.getEmail())
                .provider(oAuth2User.getProvider())
                .avatarUri(oAuth2User.getAvatarUri())
                .build();
    }
    public static UserOAuth mapToUserOAuth(OAuth2User oAuth2User) {
        return UserOAuth.builder()
                .provider(oAuth2User.getProvider())
                .providerId(oAuth2User.getProviderId())
                .build();
    }
}
