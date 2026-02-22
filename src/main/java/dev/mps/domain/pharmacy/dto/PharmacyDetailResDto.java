package dev.mps.domain.pharmacy.dto;

import dev.mps.domain.pharmacy.entity.Pharmacy;

public record PharmacyDetailResDto(
        Long id,
        String name,
        String address,
        String phoneNumber,
        String ykiho
) {
    public static PharmacyDetailResDto from(Pharmacy pharmacy) {
        return new PharmacyDetailResDto(
                pharmacy.getId(),
                pharmacy.getName(),
                pharmacy.getAddress(),
                pharmacy.getPhoneNumber(),
                pharmacy.getYkiho()
        );
    }
}
