package ducquyet.market.controller;

import ducquyet.market.dto.request.RegisterRequest;
import ducquyet.market.dto.request.SetPasswordRequest;
import ducquyet.market.dto.response.UserDto;
import ducquyet.market.dto.response.UserInfo;
import ducquyet.market.model.CustomUserDetails;
import ducquyet.market.service.interfaces.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final IUserService userService;
    @GetMapping
    ResponseEntity<List<UserDto>> getUsers() {
        return ResponseEntity.ok(userService.getUsers());
    }

    @PostMapping("set-password")
    ResponseEntity<String> setPassword(@Valid @RequestBody SetPasswordRequest passwordRequest, @AuthenticationPrincipal CustomUserDetails userDetails) {
        userService.setPassword(userDetails, passwordRequest);
        return ResponseEntity.ok("Set password successfully.Now you can use email/password to login");
    }
    @GetMapping("/me")
    ResponseEntity<UserInfo> getMe(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(userService.getUserById(userDetails.getId()));
    }
}
