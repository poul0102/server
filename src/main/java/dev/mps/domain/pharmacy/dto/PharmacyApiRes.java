package dev.mps.domain.pharmacy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PharmacyApiRes(
        Body body
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Body(
            List<PharmacyApiItemDto> items
    ) {}
}
