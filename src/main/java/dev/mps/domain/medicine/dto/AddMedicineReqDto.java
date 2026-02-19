package dev.mps.domain.medicine.dto;

import java.time.LocalDateTime;

public record AddMedicineReqDto(
        String itemSeq,
        LocalDateTime expirationDate,
        int quantity
) {
}
