package dev.mps.domain.pharmacy.dto;

import dev.mps.domain.pharmacy.entity.Pharmacy;

import java.math.BigDecimal;

public record PharmacyLocationResDto(
        Long id,
        String name,
        BigDecimal x,
        BigDecimal y,
        Double distanceKm
) {
    public static PharmacyLocationResDto from(Pharmacy pharmacy) {
        return new PharmacyLocationResDto(
                pharmacy.getId(),
                pharmacy.getName(),
                pharmacy.getX(),
                pharmacy.getY(),
                null
        );
    }

    public static PharmacyLocationResDto from(Pharmacy pharmacy, Double distanceKm) {
        return new PharmacyLocationResDto(
                pharmacy.getId(),
                pharmacy.getName(),
                pharmacy.getX(),
                pharmacy.getY(),
                distanceKm
        );
    }
}
