package dev.mps.domain.user.entity;

import dev.mps.common.BaseEntity;
import dev.mps.domain.medicine.entity.Drawer;
import dev.mps.domain.user.dto.SignupReqDto;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    private Drawer drawer;

    public void updatePassword(String password) {
        this.password = password;
    }

    @Builder
    public User(String username, String password, String name, Role role) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.role = role;
    }

    public void assignDrawer(Drawer drawer) {
        this.drawer = drawer;
        drawer.assignUser(this);
    }

    public static User create(SignupReqDto dto, String encodedPassword) {
        User user = User.builder()
                .username(dto.username())
                .password(encodedPassword)
                .name(dto.name())
                .role(Role.USER)
                .build();

        Drawer drawer = Drawer.create(user);
        user.assignDrawer(drawer);

        return user;
    }
}
