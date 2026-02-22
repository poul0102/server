package dev.mps.domain.pharmacy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PharmacyApiItemDto(
        
        @JacksonXmlProperty(localName = "ykiho")
        String ykiho,

        @JacksonXmlProperty(localName = "yadmNm")
        String name,

        @JacksonXmlProperty(localName = "addr")
        String address,

        @JacksonXmlProperty(localName = "telno")
        String phoneNumber,

        @JacksonXmlProperty(localName = "XPos")
        String xStr,

        @JacksonXmlProperty(localName = "YPos")
        String yStr,

        @JacksonXmlProperty(localName = "sgguCdNm")
        String location
) {
    public BigDecimal x() {
        try {
            return xStr != null && !xStr.isEmpty() ? new BigDecimal(xStr) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public BigDecimal y() {
        try {
            return yStr != null && !yStr.isEmpty() ? new BigDecimal(yStr) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
