package dev.mps.domain.pharmacy.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

@Schema(description = "지도 경계 정보")
public record MapBoundsDto (

        @Schema(description = "지도 남쪽 위도", example = "36.9876686")
        @DecimalMin("-90")
        @DecimalMax("90")
        BigDecimal southLat,

        @Schema(description = "지도 북쪽 위도", example = "37.4475552")
        @DecimalMin("-90")
        @DecimalMax("90")
        BigDecimal northLat,

        @Schema(description = "지도 서쪽 경도", example = "126.649505")
        @DecimalMin("-180")
        @DecimalMax("180")
        BigDecimal westLng,

        @Schema(description = "지도 동쪽 경도", example = "126.866432")
        @DecimalMin("-180")
        @DecimalMax("180")
        BigDecimal eastLng
) {}
