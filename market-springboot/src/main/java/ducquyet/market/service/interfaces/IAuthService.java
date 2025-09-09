package ducquyet.market.service.interfaces;

import ducquyet.market.dto.request.LoginRequest;
import ducquyet.market.dto.request.OAuth2Token;
import ducquyet.market.dto.request.RegisterRequest;
import ducquyet.market.dto.response.LoginResponse;
import ducquyet.market.utils.interfaces.OAuth2TokenVerifier;

public interface IAuthService {
    LoginResponse login(LoginRequest request);
    LoginResponse loginOAuth2(OAuth2Token tokenDto, OAuth2TokenVerifier tokenVerifier);
}
