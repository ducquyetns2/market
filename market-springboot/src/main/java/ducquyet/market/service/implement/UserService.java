package ducquyet.market.service.implement;

import ducquyet.market.controller.FileResourceController;
import ducquyet.market.dto.request.RegisterRequest;
import ducquyet.market.dto.request.SetPasswordRequest;
import ducquyet.market.dto.response.UserDto;
import ducquyet.market.dto.response.UserInfo;
import ducquyet.market.entity.Role;
import ducquyet.market.entity.User;
import ducquyet.market.enumerable.AuthenticationProvider;
import ducquyet.market.enumerable.RoleType;
import ducquyet.market.exception.ExistedEmailException;
import ducquyet.market.exception.JwtNotValidException;
import ducquyet.market.mapper.UserMapper;
import ducquyet.market.repository.UserRepository;
import ducquyet.market.model.CustomUserDetails;
import ducquyet.market.service.interfaces.IFileStorageService;
import ducquyet.market.service.interfaces.IRoleService;
import ducquyet.market.service.interfaces.IUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "users")
public class UserService implements IUserService {
    private final UserRepository userRepository;
    private final IRoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final IFileStorageService fileStorageService;

    @Override
    @Transactional
    public void createUser(RegisterRequest request) {
        checkDuplicateEmail(request.getEmail());
        // store avatar file
        String filename = fileStorageService.store(request.getAvatar());
        String avatarUri = createAvatarUri(filename);
        // Create User Entity
        Role userRole=roleService.getRoleByRoleType(RoleType.USER);
        var encodedPassword=passwordEncoder.encode(request.getPassword());
        var user=User.builder()
                .email(request.getEmail())
                .password(encodedPassword)
                .provider(AuthenticationProvider.LOCAl)
                .roles(Set.of(userRole))
                .avatar(filename)
                .avatarUri(avatarUri)
                .build();
        userRepository.save(user);
    }
    @Override
    public void checkDuplicateEmail(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            if (user.getPassword() != null) {
                throw new ExistedEmailException(email + " has been existed");
            }
            String providers = user.getUserOAuths().stream()
                    .map(userOAuth -> userOAuth.getProvider().name())
                    .collect(Collectors.joining(",", "[", "]"));
            throw new ExistedEmailException(email + " has been linked with: " + providers);
        });
    }

    private String createAvatarUri(String filename) {
        return MvcUriComponentsBuilder.fromMethodName(FileResourceController.class, "readAsBytes", filename)
                .build().toUri().toString();
    }

    @Cacheable
    public List<UserDto> getUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(UserMapper::mapToUserDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public void setPassword(CustomUserDetails userDetails, SetPasswordRequest passwordRequest) {
        if (userDetails.getPassword() != null) {
            throw new BadCredentialsException("account already has a password");
        }
        userRepository.updatePasswordByEmail(passwordRequest.password(), userDetails.getEmail());
    }

    @Override
    @Cacheable
    public UserInfo getUserById(Long id) {
        User user=userRepository.findById(id)
                .orElseThrow(() -> new BadCredentialsException("User with id: "+ id + " not found"));
        return UserMapper.mapToUserInfo(user);
    }
}
