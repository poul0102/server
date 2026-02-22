package dev.mps.domain.pharmacy.repository;

import dev.mps.domain.pharmacy.entity.Pharmacy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PharmacyRepository extends JpaRepository<Pharmacy, Long> {
    Optional<Pharmacy> findByNameIgnoreCase(String keyword);
}
