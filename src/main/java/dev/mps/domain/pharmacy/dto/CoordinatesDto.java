package dev.mps.domain.pharmacy.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

@Schema(description = "사용자 좌표 정보")
public record CoordinatesDto(

        @Schema(description = "사용자 위치 위도", example = "37.543603")
        @DecimalMin("-90")
        @DecimalMax("90")
        BigDecimal userLat,

        @Schema(description = "사용자 위치 경도", example = "126.995946")
        @DecimalMin("-180")
        @DecimalMax("180")
        BigDecimal userLng
) {
}
