package dev.mps.domain.medicine.repository;

import dev.mps.domain.medicine.entity.Drawer;
import dev.mps.domain.medicine.entity.Medicine;
import dev.mps.domain.medicine.entity.MedicineDrawer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface MedicineDrawerRepository extends JpaRepository<MedicineDrawer,Integer> {
    Optional<MedicineDrawer> findByDrawerAndMedicineAndExpirationDate(Drawer drawer, Medicine medicine, LocalDateTime expirationDate);
}
