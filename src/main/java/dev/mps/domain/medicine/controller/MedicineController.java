package dev.mps.domain.medicine.controller;

import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.domain.medicine.dto.AutoCompleteDto;
import dev.mps.domain.medicine.dto.MedicineDetailResDto;
import dev.mps.domain.medicine.dto.MedicineListResDto;
import dev.mps.domain.medicine.entity.Medicine;
import dev.mps.domain.medicine.service.MedicineDetailService;
import dev.mps.domain.medicine.service.MedicineQueryService;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static dev.mps.common.constant.SearchConstants.MIN_KEYWORD_LENGTH;
import static dev.mps.common.constant.SearchConstants.MAX_KEYWORD_LENGTH;

import java.util.List;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/medicines")
public class MedicineController {

    private final MedicineQueryService medicineQueryService;
    private final MedicineDetailService medicineDetailService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<MedicineListResDto>>> getMedicines(
            @RequestParam(required = false) @Size(max = MAX_KEYWORD_LENGTH) String keyword,
            @ParameterObject
            @PageableDefault(
                    size = 20,
                    sort = Medicine.ID_FIELD,
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        Page<MedicineListResDto> result = medicineQueryService.getMedicines(keyword, pageable);

        return ApiResponse.success(SuccessCode.OK, result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicineDetailResDto>> getMedicine(
            @PathVariable("id") Long id
    ) {
        return ApiResponse.success(
                SuccessCode.OK,
                medicineDetailService.getMedicine(id)
        );
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<ApiResponse<List<AutoCompleteDto>>> autoComplete(
            @RequestParam @Size(min = MIN_KEYWORD_LENGTH, max = MAX_KEYWORD_LENGTH) String keyword
    ) {
        return ApiResponse.success(SuccessCode.OK, medicineQueryService.autoComplete(keyword));
    }
}
