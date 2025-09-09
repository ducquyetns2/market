package ducquyet.market.mapper;

import ducquyet.market.dto.response.UserDto;
import ducquyet.market.dto.response.UserInfo;
import ducquyet.market.entity.User;
import ducquyet.market.model.CustomUserDetails;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class UserMapper {
    public static UserDto mapToUserDto(User user) {
        Set<String> roles = user.getRoles()
                .stream()
                .map(role -> role.getRoleType().name())
                .collect(Collectors.toSet());
        return UserDto.builder()
                .email(user.getEmail())
                .password(user.getPassword())
                .roles(roles)
                .build();
    }

    public static CustomUserDetails mapToCustomUserDetails(User user) {
        List<String> providers = user.getUserOAuths().stream()
                .map(userOAuth ->
                        userOAuth.getProvider().name()
                ).toList();
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getRoleType().name())
                .collect(Collectors.toSet());
        return CustomUserDetails.builder()
                .id(user.getId())
                .email(user.getEmail())
                .password(user.getPassword())
                .roles(roles)
                .providers(providers)
                .build();
    }
    public static UserInfo mapToUserInfo(User user) {
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getRoleType().name())
                .collect(Collectors.toSet());
        return UserInfo.builder()
                .id(user.getId())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .avatarUri(user.getAvatarUri())
                .roles(roles)
                .build();
    }
}
