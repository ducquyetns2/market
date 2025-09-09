package ducquyet.market.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import ducquyet.market.enumerable.AuthenticationProvider;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.*;

//@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(exclude = {"roles","userOAuths"})
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Email(message = "Email is not valid")
    @Column(unique = true)
    private String email;

    private String password;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "users_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @JsonManagedReference
    @NotNull
    @Builder.Default
    private Set<Role> roles=new HashSet<>();
    private String avatar;
    @NotBlank(message="avatarUri cannot be empty")
    private String avatarUri;
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AuthenticationProvider provider= AuthenticationProvider.LOCAl;
    @OneToMany(mappedBy = "user",fetch=FetchType.EAGER)
    @JsonIgnore
    @Builder.Default
    private List<UserOAuth> userOAuths=new ArrayList<>();
}

