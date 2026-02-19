package dev.mps.domain.user.entity;

import dev.mps.common.BaseEntity;
import dev.mps.domain.medicine.entity.Drawer;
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

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL,  orphanRemoval = true)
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
        drawer.setUser(this);
    }

    public Drawer getOrCreateDrawer() {
        if (this.drawer == null) {
            Drawer drawer = Drawer.create(this);
            this.assignDrawer(drawer);
        }

        return this.drawer;
    }
}
