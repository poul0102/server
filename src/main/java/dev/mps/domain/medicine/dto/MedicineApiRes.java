package dev.mps.domain.medicine.dto;

import java.util.List;

public record MedicineApiRes(
        Body body
) {
    public record Body(
            List<MedicineApiItemDto> items
    ) {}
}

