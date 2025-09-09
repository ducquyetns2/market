package ducquyet.market.service;

import ducquyet.market.dto.request.LoginRequest;
import ducquyet.market.dto.request.OAuth2Token;
import ducquyet.market.dto.response.LoginResponse;
import ducquyet.market.entity.Role;
import ducquyet.market.entity.User;
import ducquyet.market.entity.UserOAuth;
import ducquyet.market.enumerable.AuthenticationProvider;
import ducquyet.market.enumerable.RoleType;
import ducquyet.market.exception.UserHasBeenLockedException;
import ducquyet.market.mapper.UserMapper;
import ducquyet.market.model.OAuth2User;
import ducquyet.market.repository.UserOAuthRepository;
import ducquyet.market.repository.UserRepository;
import ducquyet.market.model.CustomUserDetails;
import ducquyet.market.service.implement.AuthService;
import ducquyet.market.service.implement.RoleService;
import ducquyet.market.service.interfaces.ILoginAttemptService;
import ducquyet.market.utils.interfaces.IJwtUtils;
import ducquyet.market.utils.interfaces.OAuth2TokenVerifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    IJwtUtils jwtUtils;
    @Mock
    AuthenticationManager authenticationManager;
    @Mock
    ILoginAttemptService loginAttemptService;
    @Mock
    UserRepository userRepository;
    @Mock
    UserOAuthRepository userOAuthRepository;
    @Mock
    RoleService roleService;
    @Mock
    OAuth2TokenVerifier tokenVerifier;
    @InjectMocks
    AuthService authService;
    LoginRequest request;
    OAuth2Token oAuth2Token;
    OAuth2User oAuth2User;
    User user;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(null);
        request = new LoginRequest("email", "password");
        oAuth2Token = new OAuth2Token("token");
        oAuth2User = OAuth2User.builder()
                .provider(AuthenticationProvider.FACEBOOK)
                .email("email")
                .avatarUri("avatarUri")
                .name("account")
                .providerId("providerID")
                .build();
        user = User.builder()
                .id(1L)
                .email("email")
                .build();
    }

    @Test
    void testLogin_accountIsBlocked_throwException() {
        // init
        when(loginAttemptService.isBlocked(request.getEmail())).thenReturn(true);
        // do
        assertThrows(UserHasBeenLockedException.class, () -> {
            authService.login(request);
        });
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // assert
        verify(loginAttemptService, never()).loginSucceeded(request.getEmail());
        verify(jwtUtils, never()).generateToken(any());
        verify(loginAttemptService, never()).loginFailed(request.getEmail());
        assertNull(authentication);
    }

    @Test
    void testLogin_accountWrong_throwException() {
        // init
        when(loginAttemptService.isBlocked(request.getEmail())).thenReturn(false);
        when(authenticationManager.authenticate(any())).thenThrow(
                BadCredentialsException.class
        );
        // do
        var exception = assertThrows(BadCredentialsException.class, () -> {
            authService.login(request);
        });
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        // assert
        verify(loginAttemptService, never()).loginSucceeded(request.getEmail());
        verify(jwtUtils, never()).generateToken(any());
        verify(loginAttemptService, times(1)).loginFailed(request.getEmail());
        assertNull(authentication);
        assertEquals("wrong password", exception.getMessage());
    }

    @Test
    void testLogin_loginSuccess_returnJwt() {
        // init
        CustomUserDetails userDetails = new CustomUserDetails();
        userDetails.setEmail(request.getEmail());
        var authentication = new UsernamePasswordAuthenticationToken(userDetails, null, Collections.emptyList());
        when(loginAttemptService.isBlocked(request.getEmail())).thenReturn(false);
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(jwtUtils.generateToken((UserDetails) authentication.getPrincipal()))
                .thenReturn("jwt");
        // do
        LoginResponse response = authService.login(request);
        var gettingAuthentication = SecurityContextHolder.getContext().getAuthentication();
        // assert
        verify(loginAttemptService, times(1)).loginSucceeded(request.getEmail());
        verify(loginAttemptService, never()).loginFailed(request.getEmail());
        assertNotNull(gettingAuthentication);
        assertEquals(authentication, gettingAuthentication);
        assertEquals("jwt", response.getJwt());
    }

    @Test
    void testLoginOAuth2_existingUserButNotLink_shouldCreateAndLinkUserOAuth_thenReturnJwt() {
        var customUserDetails = CustomUserDetails.builder()
                .email("email")
                .roles(Collections.emptySet())
                .build();
        when(tokenVerifier.verify(anyString())).thenReturn(oAuth2User);
        when(userRepository.findByEmail(oAuth2User.getEmail())).thenReturn(Optional.of(user));
        when(jwtUtils.generateToken(any())).thenReturn("jwt");
        user.setUserOAuths(new ArrayList<>());
        try (MockedStatic<UserMapper> mockedStatic = Mockito.mockStatic(UserMapper.class)) {
            mockedStatic.when(() -> UserMapper.mapToCustomUserDetails(user)).thenReturn(customUserDetails);
            LoginResponse response=authService.loginOAuth2(oAuth2Token,tokenVerifier);
            var authentication=SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(authentication);
            assertEquals("jwt",response.getJwt());
            verify(userRepository,never()).save(any());
        }
    }
    @Test
    void testLoginOAuth2_existingUserAndLinked_shouldReturnJwt() {
        var customUserDetails = CustomUserDetails.builder()
                .email("email")
                .roles(Collections.emptySet())
                .build();
        var userOAuth=new UserOAuth();
        userOAuth.setProvider(AuthenticationProvider.FACEBOOK);
        user.setUserOAuths(List.of(userOAuth));
        when(tokenVerifier.verify(anyString())).thenReturn(oAuth2User);
        when(userRepository.findByEmail(oAuth2User.getEmail())).thenReturn(Optional.of(user));
        when(jwtUtils.generateToken(any())).thenReturn("jwt");
        var loginResponse=authService.loginOAuth2(oAuth2Token,tokenVerifier);
        assertEquals("jwt",loginResponse.getJwt());
    }
    @Test
    void testLoginOAuth2_newUser_shouldCreateUAndLinkUserAndUserOAuth() {
        Role userRole=new Role();
        userRole.setRoleType(RoleType.USER);
        when(tokenVerifier.verify(anyString())).thenReturn(oAuth2User);
        when(userRepository.findByEmail(oAuth2User.getEmail())).thenReturn(Optional.empty());
        when(roleService.getRoleByRoleType(RoleType.USER)).thenReturn(userRole);
        when(jwtUtils.generateToken(any())).thenReturn("jwt");
        var loginResponse=authService.loginOAuth2(oAuth2Token,tokenVerifier);
        assertEquals("jwt",loginResponse.getJwt());
    }
}
