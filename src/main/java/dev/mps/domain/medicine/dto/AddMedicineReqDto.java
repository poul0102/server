package dev.mps.domain.medicine.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AddMedicineReqDto(
        @NotBlank
        String itemSeq,

        @NotNull
        LocalDateTime expirationDate,

        @Min(1)
        int quantity
) {
}
