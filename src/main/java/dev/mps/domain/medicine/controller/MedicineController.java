package dev.mps.domain.medicine.controller;

import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.domain.medicine.dto.AutoCompleteDto;
import dev.mps.domain.medicine.dto.MedicineDetailResDto;
import dev.mps.domain.medicine.dto.MedicineListResDto;
import dev.mps.domain.medicine.entity.Medicine;
import dev.mps.domain.medicine.service.MedicineDetailService;
import dev.mps.domain.medicine.service.MedicineQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Medicine", description = "약품 관련 API")
@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/medicines")
public class MedicineController {

    private final MedicineQueryService medicineQueryService;
    private final MedicineDetailService medicineDetailService;

    @Operation(
            summary = "약품 목록 조회",
            description = "키워드로 약품을 검색하고 페이징하여 조회합니다."
    )
    @GetMapping
    public ResponseEntity<ApiResponse<Page<MedicineListResDto>>> getMedicines(
            @Parameter(
                    description = "검색 키워드",
                    example = "타이레놀"
            )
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

    @Operation(
            summary = "약품 상세 조회",
            description = "해당 약품의 상세 정보를 조회합니다."
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicineDetailResDto>> getMedicine(
            @Parameter(
                    description = "조회할 약품 ID",
                    example = "1"
            )
            @PathVariable("id") Long id
    ) {
        return ApiResponse.success(
                SuccessCode.OK,
                medicineDetailService.getMedicine(id)
        );
    }

    @Operation(
            summary = "약품 상세 조회 (itemSeq)",
            description = "해당 약품의 itemSeq를 통해 상세 정보를 조회합니다."
    )
    @GetMapping("/item-seq/{itemSeq}")
    public ResponseEntity<ApiResponse<MedicineDetailResDto>> getMedicineByItemSeq(
            @Parameter(
                    description = "조회할 약품 itemSeq",
                    example = "195700020"
            )
            @PathVariable String itemSeq
    ) {
        return ApiResponse.success(
                SuccessCode.OK,
                medicineDetailService.getMedicineByItemSeq(itemSeq)
        );
    }

    @Operation(
            summary = "약품 검색 자동완성",
            description = "키워드에 맞는 약품 이름 리스트를 조회합니다."
    )
    @GetMapping("/autocomplete")
    public ResponseEntity<ApiResponse<List<AutoCompleteDto>>> autoComplete(
            @Parameter(
                    description = "자동완성 검색 키워드 (최소 2자)",
                    example = "타이"
            )
            @RequestParam @Size(min = MIN_KEYWORD_LENGTH, max = MAX_KEYWORD_LENGTH) String keyword
    ) {
        return ApiResponse.success(SuccessCode.OK, medicineQueryService.autoComplete(keyword));
    }
}
