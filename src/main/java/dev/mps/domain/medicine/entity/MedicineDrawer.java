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

    private LocalDateTime expiration_date;

    @Builder
    public MedicineDrawer(Drawer drawer, Medicine medicine, LocalDateTime expiration_date) {
        this.drawer = drawer;
        this.medicine = medicine;
        this.expiration_date = expiration_date;
    }
}
