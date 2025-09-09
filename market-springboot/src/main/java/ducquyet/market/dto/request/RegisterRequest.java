package ducquyet.market.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "email is not valid")
    private String email;

    @NotBlank(message = "password cannot be empty")
    @Size(min = 6, max = 15, message = "password should from 6 -> 15 characters")
    private String password;
    @NotNull(message="avatar cannot be null")
    private MultipartFile avatar;
    public void setEmail(String email) {
        this.email=email.toLowerCase();
    }
}
