package dev.mps.domain.medicine.dto;

import dev.mps.domain.medicine.entity.Medicine;

public record MedicineAutoCompleteDto(
        Long id,
        String itemName
) {
    public static MedicineAutoCompleteDto from(Medicine medicine) {
        return new MedicineAutoCompleteDto(
                medicine.getId(),
                medicine.getItemName()
        );
    }
}
