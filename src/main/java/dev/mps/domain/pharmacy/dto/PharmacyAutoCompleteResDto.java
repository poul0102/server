package dev.mps.domain.pharmacy.dto;

import dev.mps.domain.pharmacy.entity.Pharmacy;

public record PharmacyAutoCompleteResDto(
        Long id,
        String name,
        String location
) {
    public static  PharmacyAutoCompleteResDto from(Pharmacy pharmacy) {
        return new PharmacyAutoCompleteResDto(
                pharmacy.getId(),
                pharmacy.getName(),
                pharmacy.getLocation()
        );
    }
}
