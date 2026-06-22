package dev.mps.domain.pharmacy.dto;

import dev.mps.domain.pharmacy.entity.Pharmacy;

import java.math.BigDecimal;

public record PharmacyDetailResDto(
        Long id,
        String name,
        String address,
        String phoneNumber,
        BigDecimal x,
        BigDecimal y,
        String ykiho
) {
    public static PharmacyDetailResDto from(Pharmacy pharmacy) {
        return new PharmacyDetailResDto(
                pharmacy.getId(),
                pharmacy.getName(),
                pharmacy.getAddress(),
                pharmacy.getPhoneNumber(),
                pharmacy.getX(),
                pharmacy.getY(),
                pharmacy.getYkiho()
        );
    }
}
