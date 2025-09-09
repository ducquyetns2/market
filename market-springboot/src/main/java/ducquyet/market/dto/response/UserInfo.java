package ducquyet.market.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class UserInfo {
    private Long id;
    private String email;
    private Set<String> roles;
    private String avatar;
    private String avatarUri;
}
