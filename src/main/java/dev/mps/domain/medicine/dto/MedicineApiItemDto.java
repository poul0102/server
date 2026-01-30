package dev.mps.domain.medicine.dto;


public record MedicineApiItemDto(
    String itemSeq,
    String itemName,
    String entpName,
    String efcyQesitm,
    String useMethodQesitm,
    String atpnWarnQesitm,
    String atpnQesitm,
    String intrcQesitm,
    String seQesitm,
    String depositMethodQesitm
) {}
