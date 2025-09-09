package ducquyet.market.service;

import ducquyet.market.dto.request.RegisterRequest;
import ducquyet.market.dto.request.SetPasswordRequest;
import ducquyet.market.dto.response.UserDto;
import ducquyet.market.entity.Role;
import ducquyet.market.entity.User;
import ducquyet.market.entity.UserOAuth;
import ducquyet.market.enumerable.AuthenticationProvider;
import ducquyet.market.enumerable.RoleType;
import ducquyet.market.exception.ExistedEmailException;
import ducquyet.market.mapper.UserMapper;
import ducquyet.market.repository.UserRepository;
import ducquyet.market.model.CustomUserDetails;
import ducquyet.market.service.implement.UserService;
import ducquyet.market.service.interfaces.IFileStorageService;
import ducquyet.market.service.interfaces.IRoleService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @InjectMocks
    UserService userService;
    @Mock
    UserRepository userRepository;
    @Mock
    IRoleService roleService;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    IFileStorageService storageService;

    @Test
    void testCheckDuplicateEmail_shouldSuccess() {
        String email = "email";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        userService.checkDuplicateEmail(email);
        verify(userRepository, times(1)).findByEmail(email);
    }

    @Test
    void testCheckDuplicateEmail_shouldThrowException_whenEmailExistWithPassword() {
        String email = "email";
        User user = User.builder()
                .email(email)
                .password("password")
                .build();
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        ExistedEmailException exception = Assertions.assertThrows(ExistedEmailException.class, () -> {
            userService.checkDuplicateEmail(email);
        });
        verify(userRepository, times(1)).findByEmail(email);
        assertEquals(email + " has been existed", exception.getMessage());
    }
    @Test
    void testCheckDuplicateEmail_shouldThrowException_whenEmailHasBeenLinked() {
        String email="email";
        User user=User.builder()
                .email("email")
                .password(null)
                .build();
        // create userOauth
        UserOAuth googleOAuth=new UserOAuth();
        googleOAuth.setProvider(AuthenticationProvider.GOOGLE);
        UserOAuth facebookOauth=new UserOAuth();
        facebookOauth.setProvider(AuthenticationProvider.FACEBOOK);
        // link with user
        user.setUserOAuths(List.of(googleOAuth,facebookOauth));
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        ExistedEmailException exception=assertThrows(ExistedEmailException.class,() -> {
           userService.checkDuplicateEmail(email);
        });
        String message=exception.getMessage();
        verify(userRepository, times(1)).findByEmail(email);
        assertTrue(message.startsWith(email + " has been linked with: "));
        assertTrue(message.contains(AuthenticationProvider.GOOGLE.name()));
        assertTrue(message.contains(AuthenticationProvider.FACEBOOK.name()));
    }

    @Test
    void testCreateAvatarUri_shouldReturnSuccessUri() {
        var request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        String avatar = "avatar.pgn";
        String avatarUri = ReflectionTestUtils.invokeMethod(userService, "createAvatarUri", avatar);
        assertNotNull(avatarUri);
        assertTrue(avatarUri.endsWith("/public/files/" + avatar));
    }

    @Test
    void testSetPassword_shouldThrowException_whenPasswordAlreadyExisted() {
        var userDetails = Mockito.mock(CustomUserDetails.class);
        var setPasswordRequest = new SetPasswordRequest("newPassword");
        when(userDetails.getPassword()).thenReturn("password");
        var exception = Assertions.assertThrows(BadCredentialsException.class, () -> {
            userService.setPassword(userDetails, setPasswordRequest);
        });
        assertEquals("account already has a password", exception.getMessage());
        verify(userRepository, never()).updatePasswordByEmail(anyString(), anyString());
    }

    @Test
    void testSetPassword_shouldSetPassword_whenPasswordNull() {
        var userDetails = CustomUserDetails.builder()
                .email("email")
                .password(null)
                .build();
        var setPasswordRequest = new SetPasswordRequest("newPassword");
        userService.setPassword(userDetails, setPasswordRequest);
        verify(userRepository, times(1))
                .updatePasswordByEmail(setPasswordRequest.password(), userDetails.getEmail());
    }

    @Test
    void testGetUsers_shouldReturnEmptyMappedUserDtoList() {
        when(userRepository.findAll()).thenReturn(Collections.EMPTY_LIST);
        List<UserDto> userDtos = userService.getUsers();
        assertEquals(0, userDtos.size());
    }

    @Test
    void testGetUsers_shouldReturnMappedUserDtoList() {
        User user1 = User.builder()
                .email("email1")
                .build();
        User user2 = User.builder()
                .email("email2")
                .build();
        when(userRepository.findAll()).thenReturn(List.of(user1, user2));
        try (MockedStatic<UserMapper> mockedStatic = mockStatic(UserMapper.class)) {
            mockedStatic.when(() -> {
                UserMapper.mapToUserDto(user1);
            }).thenReturn(UserDto.builder()
                    .email("email1")
                    .build());
            mockedStatic.when(() -> {
                UserMapper.mapToUserDto(user2);
            }).thenReturn(UserDto.builder()
                    .email("email2")
                    .build());
            List<UserDto> userDtos = userService.getUsers();
            assertEquals(2, userDtos.size());
            assertEquals("email1", userDtos.getFirst().getEmail());
            assertEquals("email2", userDtos.get(1).getEmail());
        }
    }

    @Test
    void testStoreUser_shouldSaveUser() {
        var httpRequest = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(httpRequest));
        MultipartFile file = mock(MultipartFile.class);
        RegisterRequest request = RegisterRequest.builder()
                .email("email")
                .password("password")
                .avatar(file)
                .build();
        Role userRole = Role.builder()
                .roleType(RoleType.USER)
                .build();
        when(storageService.store(request.getAvatar())).thenReturn("avatar.pgn");
        when(roleService.getRoleByRoleType(RoleType.USER)).thenReturn(userRole);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword");
        userService.createUser(request);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(captor.capture());
        User savedUser = captor.getValue();
        assertEquals(request.getEmail(), savedUser.getEmail());
        assertTrue(savedUser.getRoles().contains(userRole));
        assertEquals("encodedPassword", savedUser.getPassword());
        assertEquals("avatar.pgn", savedUser.getAvatar());
    }
}
