package dev.mps.domain.medicine.repository;

import dev.mps.domain.medicine.entity.Medicine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    Optional<Medicine> findByItemSeq(String itemSeq);

    Page<Medicine> findByItemNameContainingIgnoreCase(String keyword, Pageable pageable);

    List<Medicine> findTop10ByItemNameContainingIgnoreCase(String keyword);
}
