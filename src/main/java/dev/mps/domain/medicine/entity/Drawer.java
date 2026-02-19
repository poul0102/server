package dev.mps.domain.medicine.entity;

import dev.mps.common.BaseEntity;
import dev.mps.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Drawer extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    public void setUser(User user) {
        this.user = user;
    }

    @OneToMany(mappedBy = "drawer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MedicineDrawer> medicineDrawers = new ArrayList<>();

    public void addMedicine(MedicineDrawer medicineDrawer) {
        medicineDrawers.add(medicineDrawer);
        medicineDrawer.setDrawer(this);
    }

    public static Drawer create(User user) {
        Drawer drawer = new Drawer();
        drawer.setUser(user);
        return drawer;
    }
}
