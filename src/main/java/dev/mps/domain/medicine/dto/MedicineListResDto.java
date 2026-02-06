package dev.mps.domain.medicine.dto;

import dev.mps.domain.medicine.entity.Medicine;

public record MedicineListResDto(
        Long id,
        String itemSeq,
        String itemName,
        String entpName
) {
    public static MedicineListResDto from(Medicine medicine) {
        return new MedicineListResDto(
                medicine.getId(),
                medicine.getItemSeq(),
                medicine.getItemName(),
                medicine.getEntpName()
        );
    }
}
