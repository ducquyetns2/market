package ducquyet.market.service.implement;

import ducquyet.market.dto.request.LoginRequest;
import ducquyet.market.dto.request.OAuth2Token;
import ducquyet.market.dto.response.LoginResponse;
import ducquyet.market.entity.Role;
import ducquyet.market.entity.User;
import ducquyet.market.entity.UserOAuth;
import ducquyet.market.enumerable.AuthenticationProvider;
import ducquyet.market.enumerable.RoleType;
import ducquyet.market.exception.UserHasBeenLockedException;
import ducquyet.market.mapper.OAuth2UserMapper;
import ducquyet.market.mapper.UserMapper;
import ducquyet.market.model.OAuth2User;
import ducquyet.market.repository.UserOAuthRepository;
import ducquyet.market.repository.UserRepository;
import ducquyet.market.service.interfaces.IAuthService;
import ducquyet.market.service.interfaces.ILoginAttemptService;
import ducquyet.market.utils.interfaces.IJwtUtils;
import ducquyet.market.utils.interfaces.OAuth2TokenVerifier;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService {
    private final IJwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final ILoginAttemptService loginAttemptService;
    private final UserRepository userRepository;
    private final UserOAuthRepository userOAuthRepository;
    private final RoleService roleService;

    @Override
    public LoginResponse login(LoginRequest request) {
        if (loginAttemptService.isBlocked(request.getEmail())) {
            throw new UserHasBeenLockedException("Account has been locked due to multiple incorrect entries." +
                    "Please try later again. ");
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            loginAttemptService.loginSucceeded(request.getEmail());
            String token = jwtUtils.generateToken((UserDetails) authentication.getPrincipal());
            return new LoginResponse(token);
        } catch (BadCredentialsException exception) {
            loginAttemptService.loginFailed(request.getEmail());
            throw new BadCredentialsException("wrong password");
        }
    }

    @Override
    @Transactional
    public LoginResponse loginOAuth2(OAuth2Token tokenDto, OAuth2TokenVerifier tokenVerifier) {
        OAuth2User oAuth2User = tokenVerifier.verify(tokenDto.token());
        User user=resolveOAuth2User(oAuth2User);
        UserDetails userDetails = UserMapper.mapToCustomUserDetails(user);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtUtils.generateToken(userDetails);
        return new LoginResponse(token);
    }
    private User resolveOAuth2User(OAuth2User oAuth2User) {
        return userRepository.findByEmail(oAuth2User.getEmail())
                .map(user -> {
                    linkWithUserOAuthIfNeeded(user,oAuth2User);
                    return user;
                }).orElseGet(() -> createUserAndUserOAuth(oAuth2User));
    }

    private void linkWithUserOAuthIfNeeded(User user, OAuth2User oAuth2User) {
        List<AuthenticationProvider> providers=user.getUserOAuths().stream()
                .map(UserOAuth::getProvider)
                .toList();
        if(!providers.contains(oAuth2User.getProvider())) {
            // link with UserOAuth
            UserOAuth newUserOAuth=OAuth2UserMapper.mapToUserOAuth(oAuth2User);
            newUserOAuth.setUser(user);
            userOAuthRepository.save(newUserOAuth);
        }
    }

    private User createUserAndUserOAuth(OAuth2User oAuth2User) {
        // create new User
        User newUser=OAuth2UserMapper.mapToUser(oAuth2User);
        Role userRole=roleService.getRoleByRoleType(RoleType.USER);
        newUser.setRoles(Set.of(userRole));
        userRepository.save(newUser);
        // create new UserOAuth
        UserOAuth newUserOAuth=OAuth2UserMapper.mapToUserOAuth(oAuth2User);
        newUserOAuth.setUser(newUser);
        userOAuthRepository.save(newUserOAuth);
        // link with userOAuth
        newUser.setUserOAuths(List.of(newUserOAuth));
        return newUser;
    }
}
