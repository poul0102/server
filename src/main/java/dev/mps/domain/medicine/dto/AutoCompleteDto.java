package dev.mps.domain.medicine.dto;

public record AutoCompleteDto(
        String itemName
) {
    public static AutoCompleteDto from(String itemName) {
        return new AutoCompleteDto(itemName);
    }
}
