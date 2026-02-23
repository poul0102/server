package dev.mps.domain.pharmacy.controller;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.domain.pharmacy.dto.PharmacyAutoCompleteResDto;
import dev.mps.domain.pharmacy.dto.PharmacyDetailResDto;
import dev.mps.domain.pharmacy.dto.PharmacyLocationResDto;
import dev.mps.domain.pharmacy.service.PharmacyService;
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

@RestController
@Validated
@RequestMapping("/api/pharmacies")
@RequiredArgsConstructor
public class PharmacyController {

    private final PharmacyService pharmacyService;

    @GetMapping("/locations")
    public ResponseEntity<ApiResponse<List<PharmacyLocationResDto>>> getPharmacyLocations(
            @RequestParam @DecimalMin("-90") @DecimalMax("90") BigDecimal southLat,
            @RequestParam @DecimalMin("-90") @DecimalMax("90") BigDecimal northLat,
            @RequestParam @DecimalMin("-180") @DecimalMax("180") BigDecimal westLng,
            @RequestParam @DecimalMin("-180") @DecimalMax("180")BigDecimal eastLng
    ) {
        return ApiResponse.success(
                SuccessCode.OK,
                pharmacyService.getPharmacyLocations(southLat, northLat, westLng, eastLng)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PharmacyDetailResDto>> getPharmacy(
            @PathVariable Long id
    ) {
        return ApiResponse.success(SuccessCode.OK, pharmacyService.getPharmacyDetail(id));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<PharmacyLocationResDto>>> searchPharmacy(
            @RequestParam @Size(min = MIN_KEYWORD_LENGTH, max = MAX_KEYWORD_LENGTH) String keyword,
            @RequestParam(required = false) @DecimalMin("-90") @DecimalMax("90") BigDecimal userLat,
            @RequestParam(required = false) @DecimalMin("-180") @DecimalMax("180") BigDecimal userLng
    ) {
        if ((userLat == null) != (userLng == null)) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        return ApiResponse.success(SuccessCode.OK, pharmacyService.searchPharmacy(keyword, userLat, userLng));
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<ApiResponse<List<PharmacyAutoCompleteResDto>>> autoComplete(
            @RequestParam @Size(min = MIN_KEYWORD_LENGTH, max = MAX_KEYWORD_LENGTH) String keyword
    ) {
        return ApiResponse.success(SuccessCode.OK, pharmacyService.autoComplete(keyword));
    }
}
