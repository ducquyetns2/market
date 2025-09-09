package ducquyet.market.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.Collection;
import java.util.Set;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomUserDetails implements UserDetails, Serializable {
    private Long id;
    private String email;
    private String password;
    @Builder.Default
    private Boolean accountNonExpired=true;
    @Builder.Default
    private Boolean accountNonLocked=true;
    @Builder.Default
    private Boolean credentialsNonExpired=true;
    @Builder.Default
    private Boolean enabled=true;
    private Set<String> roles;
    @JsonIgnore
    private String username;
    private List<String> providers;
    @JsonIgnore
    private Collection<SimpleGrantedAuthority> authorities;
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream().map(SimpleGrantedAuthority::new)
                .toList();
    }

    @Override
    public String getUsername() {
        return this.email;
    }
}
