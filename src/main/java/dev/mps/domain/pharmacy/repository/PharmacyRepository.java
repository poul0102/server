package dev.mps.domain.pharmacy.repository;

import dev.mps.domain.pharmacy.entity.Pharmacy;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PharmacyRepository extends JpaRepository<Pharmacy, Long> {
    Optional<Pharmacy> findByNameIgnoreCase(String keyword);

    @Query("""
            select p
            from Pharmacy p
            where lower(p.name) like lower(concat(:keyword, '%')) escape '\\'
            order by p.name asc
            """)
    List<Pharmacy> findPharmaciesForAutoComplete(String keyword, Pageable pageable);
}
