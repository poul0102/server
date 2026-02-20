package dev.mps.domain.medicine.entity;

import dev.mps.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MedicineDrawer extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drawer_id", nullable = false)
    private Drawer drawer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    private LocalDateTime expirationDate;

    private int quantity;

    @Builder
    public MedicineDrawer(Medicine medicine, LocalDateTime expirationDate,  int quantity) {
        this.medicine = medicine;
        this.expirationDate = expirationDate;
        this.quantity = quantity;
    }

    public void assignDrawer(Drawer drawer) {
        this.drawer = drawer;
    }

    public void addQuantity(int quantity) {
        this.quantity += quantity;
    }

    public void update(LocalDateTime expirationDate, int quantity) {
        this.expirationDate = expirationDate;
        this.quantity = quantity;
    }
}
