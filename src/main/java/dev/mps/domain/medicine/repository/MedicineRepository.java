package dev.mps.domain.medicine.repository;

import dev.mps.domain.medicine.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    Optional<Medicine> findByItemSeq(String itemSeq);
}
