package dev.mps.domain.medicine.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record UpdateMedicineReqDto(
        @NotNull(message = "유통기한은 필수입니다.")
        LocalDateTime expirationDate,

        @Min(value = 1, message = "수량은 최소 1 이상이어야 합니다.")
        int quantity
) {
}
