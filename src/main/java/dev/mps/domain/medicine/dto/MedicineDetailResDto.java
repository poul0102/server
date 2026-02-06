package dev.mps.domain.medicine.dto;

import dev.mps.domain.medicine.entity.Medicine;

public record MedicineDetailResDto(
        Long id,
        String itemSeq,
        String itemName,
        String entpName,
        String information
) {
    public static MedicineDetailResDto from(Medicine medicine) {
        return new MedicineDetailResDto(
                medicine.getId(),
                medicine.getItemSeq(),
                medicine.getItemName(),
                medicine.getEntpName(),
                medicine.getInformation()
        );
    }
}
