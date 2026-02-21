package dev.mps.domain.medicine.repository;

import dev.mps.domain.medicine.entity.Drawer;
import dev.mps.domain.medicine.entity.Medicine;
import dev.mps.domain.medicine.entity.MedicineDrawer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Optional;

public interface MedicineDrawerRepository extends JpaRepository<MedicineDrawer, Long> {
    Optional<MedicineDrawer> findByDrawerAndMedicineAndExpirationDate(Drawer drawer, Medicine medicine, LocalDateTime expirationDate);

    @EntityGraph(attributePaths = {"medicine"})
    Page<MedicineDrawer> findByDrawerOrderByExpirationDateAsc(Drawer drawer, Pageable pageable);

    Optional<MedicineDrawer> findByIdAndDrawer(Long id, Drawer drawer);

    @EntityGraph(attributePaths = {"medicine"})
    @Query("""
            select md
            from MedicineDrawer md
            where md.drawer = :drawer
                and lower(md.medicine.itemName) like lower(concat('%', :keyword, '%')) escape '\\'
            order by md.expirationDate asc
            """)
    Page<MedicineDrawer> searchByDrawerAndItemName(Drawer drawer, String keyword, Pageable pageable);

    @Query("""
            select distinct md.medicine.itemName
            from MedicineDrawer md
            where md.drawer = :drawer
                and lower(md.medicine.itemName) like lower(concat(:keyword, '%')) escape '\\'
            order by md.medicine.itemName asc
            """)
    Slice<String> findDistinctMedicineNamesForAutoComplete(Drawer drawer, String keyword, Pageable pageable);
}
