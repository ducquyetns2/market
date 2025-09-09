package ducquyet.market.service.interfaces;

import ducquyet.market.dto.request.RegisterRequest;
import ducquyet.market.dto.request.SetPasswordRequest;
import ducquyet.market.dto.response.UserDto;
import ducquyet.market.dto.response.UserInfo;
import ducquyet.market.model.CustomUserDetails;

import java.util.List;

public interface IUserService {
    void checkDuplicateEmail(String email);
    void createUser(RegisterRequest request);
    List<UserDto> getUsers();
    void setPassword(CustomUserDetails userDetails, SetPasswordRequest passwordRequest);
    UserInfo getUserById(Long id);
}
