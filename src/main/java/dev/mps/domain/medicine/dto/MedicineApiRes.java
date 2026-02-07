package dev.mps.domain.medicine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MedicineApiRes(
        Body body
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Body(
            List<MedicineApiItemDto> items
    ) {}
}

