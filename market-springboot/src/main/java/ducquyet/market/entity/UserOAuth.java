package ducquyet.market.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ducquyet.market.enumerable.AuthenticationProvider;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name="user_oauth")
@NoArgsConstructor
@AllArgsConstructor
@Data
@EqualsAndHashCode(callSuper = false)
@SuperBuilder
public class UserOAuth extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique=true)
    private String providerId;
    @Enumerated(EnumType.STRING)
    private AuthenticationProvider provider;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="userId",referencedColumnName = "id")
    @JsonIgnore
    private User user;
}
