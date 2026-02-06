package dev.mps.domain.medicine.repository;

import dev.mps.domain.medicine.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineRepository  extends JpaRepository<Medicine, Long> {
}
