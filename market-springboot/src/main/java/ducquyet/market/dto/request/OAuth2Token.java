package ducquyet.market.dto.request;

import jakarta.validation.constraints.NotBlank;

public record OAuth2Token(@NotBlank(message = "token cannot be empty") String token) {
}
