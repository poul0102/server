package dev.mps.domain.medicine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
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
