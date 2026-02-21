package dev.mps.domain.medicine.repository;

import dev.mps.domain.medicine.entity.Medicine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    Optional<Medicine> findByItemSeq(String itemSeq);

    @Query("""
            select m
            from Medicine m
            where lower(m.itemName) like lower(concat('%', :keyword, '%')) escape '\\'
            """)
    Page<Medicine> searchByItemName(String keyword, Pageable pageable);

    @Query("""
            select distinct m.itemName
            from Medicine m
            where lower(m.itemName) like lower(concat(:keyword, '%')) escape '\\'
            order by m.itemName asc
            """)
    Slice<String> findMedicineNamesForAutoComplete(String keyword, Pageable pageable);
}
