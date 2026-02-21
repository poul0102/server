package dev.mps.domain.medicine.repository;

import dev.mps.domain.medicine.entity.Drawer;
import dev.mps.domain.medicine.entity.Medicine;
import dev.mps.domain.medicine.entity.MedicineDrawer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MedicineDrawerRepository extends JpaRepository<MedicineDrawer, Long> {
    Optional<MedicineDrawer> findByDrawerAndMedicineAndExpirationDate(Drawer drawer, Medicine medicine, LocalDateTime expirationDate);

    @EntityGraph(attributePaths = {"medicine"})
    List<MedicineDrawer> findByDrawerOrderByExpirationDateAsc(Drawer drawer);

    Optional<MedicineDrawer> findByIdAndDrawer(Long id, Drawer drawer);
}
