package dev.mps.domain.pharmacy.repository;

import dev.mps.domain.pharmacy.entity.Pharmacy;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PharmacyRepository extends JpaRepository<Pharmacy, Long> {
    // TODO : 사용자와 가장 가까운 약국 조회로 변경
    Optional<Pharmacy> findFirstByNameIgnoreCaseOrderByIdAsc(String keyword);

    @Query("""
            select p
            from Pharmacy p
            where lower(p.name) like lower(concat(:keyword, '%')) escape '\\'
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
}
