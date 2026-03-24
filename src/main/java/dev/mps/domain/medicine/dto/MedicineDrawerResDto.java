package dev.mps.domain.medicine.dto;

import dev.mps.domain.medicine.entity.MedicineDrawer;

import java.time.LocalDate;

public record MedicineDrawerResDto(
        Long id,
        String itemSeq,
        String itemName,
        LocalDate expirationDate,
        int quantity
) {
    public static MedicineDrawerResDto from(MedicineDrawer medicineDrawer) {
        return new MedicineDrawerResDto(
                medicineDrawer.getId(),
                medicineDrawer.getMedicine().getItemSeq(),
                medicineDrawer.getMedicine().getItemName(),
                medicineDrawer.getExpirationDate(),
                medicineDrawer.getQuantity()
        );
    }
}
