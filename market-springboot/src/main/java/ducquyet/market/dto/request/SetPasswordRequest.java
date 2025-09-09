package ducquyet.market.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SetPasswordRequest(@NotBlank(message="Password cannot empty") String password) {
}
