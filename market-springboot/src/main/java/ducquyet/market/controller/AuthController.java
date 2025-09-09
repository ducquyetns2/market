package ducquyet.market.controller;

import ducquyet.market.dto.request.LoginRequest;
import ducquyet.market.dto.request.OAuth2Token;
import ducquyet.market.dto.request.RegisterRequest;
import ducquyet.market.dto.response.LoginResponse;
import ducquyet.market.service.implement.UserService;
import ducquyet.market.service.interfaces.IAuthService;
import ducquyet.market.service.interfaces.IUserService;
import ducquyet.market.utils.implement.FacebookTokenVerifier;
import ducquyet.market.utils.implement.GoogleTokenVerifier;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final IAuthService authService;
    private final FacebookTokenVerifier facebookTokenVerifier;
    private final GoogleTokenVerifier googleTokenVerifier;
    private final IUserService userService;

    @PostMapping("login")
    ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
    @PostMapping("login/google")
    ResponseEntity<LoginResponse> loginWithGoogle(@Valid @RequestBody OAuth2Token oAuth2Token) {
        System.out.println(oAuth2Token);
        return ResponseEntity.ok(authService.loginOAuth2(oAuth2Token,googleTokenVerifier));
    }
    @PostMapping("login/facebook")
    ResponseEntity<LoginResponse> loginWithFacebook(@Valid @RequestBody OAuth2Token oAuth2Token) {
        return ResponseEntity.ok(authService.loginOAuth2(oAuth2Token,facebookTokenVerifier));
    }
    @PostMapping(path="register",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<String> createUser(@Valid @ModelAttribute RegisterRequest request) {
        userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("Register success");
    }
}
