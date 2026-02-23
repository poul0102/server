package dev.mps.domain.pharmacy.repository;

import dev.mps.domain.pharmacy.entity.Pharmacy;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface PharmacyRepository extends JpaRepository<Pharmacy, Long> {
    @Query("""
            select p
            from Pharmacy p
            where p.name like concat(:keyword, '%') escape '\\'
            """)
    List<Pharmacy> searchPharmacy(String keyword, Pageable pageable);

    @Query("""
            select p
            from Pharmacy p
            where p.name like concat(:keyword, '%') escape '\\'
            order by p.name asc
            """)
    List<Pharmacy> findPharmaciesForAutoComplete(String keyword, Pageable pageable);

    // 지도 영역 조회
    @Query("""
            select p
            from Pharmacy p
            where p.y between :southLat and :northLat
                and p.x between :westLng and :eastLng
            """)
    List<Pharmacy> findByMapBounds(
            BigDecimal southLat,
            BigDecimal northLat,
            BigDecimal westLng,
            BigDecimal eastLng
    );

    @Query("""
            select p
            from Pharmacy p
            where p.name like concat(:keyword, '%') escape '\\'
                and p.y between :southLat and :northLat
                and p.x between :westLng and :eastLng
            """)
    List<Pharmacy> searchPharmacyInBox(
            String keyword,
            BigDecimal southLat,
            BigDecimal northLat,
            BigDecimal westLng,
            BigDecimal eastLng,
            Pageable pageable
    );
}
