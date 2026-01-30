package dev.mps.domain.medicine.dto;

import java.util.List;

public record MedicineApiResDto(
        Body body
) {
    public record Body(
            List<MedicineApiItemDto> items
    ) {}
}

