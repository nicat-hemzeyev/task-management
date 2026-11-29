package az.company.task_management.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"password"})
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Integer id;
    @Column(name = "username", nullable = false, unique = true, length = 30)
    String username;
    @Column(name = "password", nullable = false, length = 255)
    String password;
    @Column(name = "email", nullable = false, unique = true, length = 40)
    String email;
    @Column(name = "first_name", length = 40)
    String firstName;
    @Column(name = "last_name", length = 40)
    String lastName;
    @Column(name = "is_enabled")
    boolean isEnabled;

    @PrePersist
    public void onCreate() {
        isEnabled = true;

    }
}
