package ducquyet.market.model;

import ducquyet.market.enumerable.AuthenticationProvider;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OAuth2User {
    private AuthenticationProvider provider;
    private String providerId;
    private String email;
    private String name;
    private String avatarUri;
}
