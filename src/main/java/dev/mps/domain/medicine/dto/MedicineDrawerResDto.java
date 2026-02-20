package dev.mps.domain.medicine.dto;

import dev.mps.domain.medicine.entity.MedicineDrawer;

import java.time.LocalDateTime;

public record MedicineDrawerResDto(
        String itemSeq,
        String itemName,
        LocalDateTime expirationDate,
        int quantity
) {
    public static MedicineDrawerResDto from(MedicineDrawer medicineDrawer) {
        return new MedicineDrawerResDto(
                medicineDrawer.getMedicine().getItemSeq(),
                medicineDrawer.getMedicine().getItemName(),
                medicineDrawer.getExpirationDate(),
                medicineDrawer.getQuantity()
        );
    }
}
