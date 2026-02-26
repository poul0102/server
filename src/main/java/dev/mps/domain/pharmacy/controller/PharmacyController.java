package dev.mps.domain.pharmacy.controller;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.domain.pharmacy.dto.PharmacyAutoCompleteResDto;
import dev.mps.domain.pharmacy.dto.PharmacyDetailResDto;
import dev.mps.domain.pharmacy.dto.PharmacyLocationResDto;
import dev.mps.domain.pharmacy.service.PharmacyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static dev.mps.common.constant.SearchConstants.MIN_KEYWORD_LENGTH;
import static dev.mps.common.constant.SearchConstants.MAX_KEYWORD_LENGTH;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Pharmacy", description = "약국 지도 관련 API")
@RestController
@Validated
@RequestMapping("/api/pharmacies")
@RequiredArgsConstructor
public class PharmacyController {

    private final PharmacyService pharmacyService;

    @Operation(
            summary = "약국 위치 조회",
            description = "사용자가 보고 있는 화면 내에 있는 약국을 조회합니다."
    )
    @GetMapping("/locations")
    public ResponseEntity<ApiResponse<List<PharmacyLocationResDto>>> getPharmacyLocations(
            @Parameter(
                    description = "지도 남쪽 위도",
                    example = "36.9876686"
            )
            @RequestParam @DecimalMin("-90") @DecimalMax("90") BigDecimal southLat,

            @Parameter(
                    description = "지도 북쪽 위도",
                    example = "37.4475552"
            )
            @RequestParam @DecimalMin("-90") @DecimalMax("90") BigDecimal northLat,

            @Parameter(
                    description = "지도 서쪽 경도",
                    example = "126.649505"
            )
            @RequestParam @DecimalMin("-180") @DecimalMax("180") BigDecimal westLng,

            @Parameter(
                    description = "지도 동쪽 경도",
                    example = "126.866432"
            )
            @RequestParam @DecimalMin("-180") @DecimalMax("180")BigDecimal eastLng
    ) {
        return ApiResponse.success(
                SuccessCode.OK,
                pharmacyService.getPharmacyLocations(southLat, northLat, westLng, eastLng)
        );
    }

    @Operation(
            summary = "약국 상세 조회",
            description = "해당 약국의 상세 정보를 조회합니다."
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PharmacyDetailResDto>> getPharmacy(
            @Parameter(
                    description = "조회할 약국 ID",
                    example = "1"
            )
            @PathVariable Long id
    ) {
        return ApiResponse.success(SuccessCode.OK, pharmacyService.getPharmacyDetail(id));
    }

    @Operation(
            summary = "약국 검색",
            description = "키워드로 약국을 검색하고 조회합니다. 사용자의 위치가 있다면 거리도 표시됩니다."
    )
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<PharmacyLocationResDto>>> searchPharmacy(
            @Parameter(
                    description = "검색 키워드",
                    example = "서울"
            )
            @RequestParam @Size(min = MIN_KEYWORD_LENGTH, max = MAX_KEYWORD_LENGTH) String keyword,

            @Parameter(
                    description = "사용자 위치 위도",
                    example = "37.543603"
            )
            @RequestParam(required = false) @DecimalMin("-90") @DecimalMax("90") BigDecimal userLat,

            @Parameter(
                    description = "사용자 위치 경도",
                    example = "126.995946"
            )
            @RequestParam(required = false) @DecimalMin("-180") @DecimalMax("180") BigDecimal userLng
    ) {
        if ((userLat == null) != (userLng == null)) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        return ApiResponse.success(SuccessCode.OK, pharmacyService.searchPharmacy(keyword, userLat, userLng));
    }

    @Operation(
            summary = "약국 검색 자동완성",
            description = "키워드에 맞는 약국 이름 리스트를 조회합니다. 동일한 이름의 약국이 존재할 수 있기에 시/군/구 위치도 표시됩니다."
    )
    @GetMapping("/autocomplete")
    public ResponseEntity<ApiResponse<List<PharmacyAutoCompleteResDto>>> autoComplete(
            @Parameter(
                    description = "자동완성 검색 키워드 (최소 2자)",
                    example = "서울"
            )
            @RequestParam @Size(min = MIN_KEYWORD_LENGTH, max = MAX_KEYWORD_LENGTH) String keyword
    ) {
        return ApiResponse.success(SuccessCode.OK, pharmacyService.autoComplete(keyword));
    }
}
