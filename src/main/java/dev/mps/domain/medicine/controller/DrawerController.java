package dev.mps.domain.medicine.controller;

import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.common.security.CustomUserDetails;
import dev.mps.domain.medicine.dto.AddMedicineReqDto;
import dev.mps.domain.medicine.dto.AutoCompleteDto;
import dev.mps.domain.medicine.dto.MedicineDrawerResDto;
import dev.mps.domain.medicine.dto.UpdateMedicineReqDto;
import dev.mps.domain.medicine.service.DrawerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import static dev.mps.common.constant.SearchConstants.MIN_KEYWORD_LENGTH;
import static dev.mps.common.constant.SearchConstants.MAX_KEYWORD_LENGTH;

import java.util.List;

@Tag(name = "Drawer", description = "약품 서랍 관련 API")
@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/drawer")
public class DrawerController {

    private final DrawerService drawerService;

    @Operation(
            summary = "약품 저장",
            description = "해당 약품을 유통기한, 수량과 함께 약품 서랍에 저장합니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "저장할 약품 정보"
            )
    )
    @PostMapping("/medicines")
    public ResponseEntity<ApiResponse<Void>> addMedicine(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid AddMedicineReqDto addMedicineReqDto
    ) {
        drawerService.addMedicine(userDetails.getId(), addMedicineReqDto);
        return ApiResponse.success(SuccessCode.CREATED, null);
    }

    @Operation(
            summary = "약품 서랍 목록 조회",
            description = "키워드로 약품을 검색하고 페이징하여 조회합니다."
    )
    @GetMapping("/medicines")
    public ResponseEntity<ApiResponse<Page<MedicineDrawerResDto>>> getMyMedicines(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(
                    description = "검색 키워드",
                    example = "타이레놀"
            )
            @RequestParam(required = false) @Size(max = MAX_KEYWORD_LENGTH) String keyword,
            @ParameterObject
            @PageableDefault(
                    size = 20,
                    sort = "expirationDate",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        Page<MedicineDrawerResDto> result =
                drawerService.getMedicines(userDetails.getId(), keyword, pageable);

        return ApiResponse.success(SuccessCode.OK, result);
    }

    @Operation(
            summary = "약품 삭제",
            description = "해당 약품을 약품 서랍에서 삭제합니다."
    )
    @DeleteMapping("/medicines/{medicineDrawerId}")
    public ResponseEntity<ApiResponse<Void>> deleteMedicine(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(
                    description = "삭제할 약품 서랍의 약품 ID",
                    example = "1"
            )
            @PathVariable Long medicineDrawerId
    ) {
        drawerService.deleteMedicine(userDetails.getId(), medicineDrawerId);
        return ApiResponse.success(SuccessCode.DELETED, null);
    }

    @Operation(
            summary = "저장된 약품 정보 수정",
            description = "해당 약품의 유통기한 또는 수량을 수정합니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "수정할 약품 정보"
            )
    )
    @PutMapping("/medicines/{medicineDrawerId}")
    public ResponseEntity<ApiResponse<MedicineDrawerResDto>> updateMedicine(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(
                    description = "수정할 약품 서랍의 약품 ID",
                    example = "1"
            )
            @PathVariable Long medicineDrawerId,
            @RequestBody @Valid UpdateMedicineReqDto updateMedicineReqDto
    ) {
        MedicineDrawerResDto updated = drawerService.updateMedicine(userDetails.getId(), medicineDrawerId, updateMedicineReqDto);
        return ApiResponse.success(SuccessCode.UPDATED, updated);
    }

    @Operation(
            summary = "약품 서랍 검색 자동완성",
            description = "키워드에 맞는 약품 이름 리스트를 조회합니다."
    )
    @GetMapping("/medicines/autocomplete")
    public ResponseEntity<ApiResponse<List<AutoCompleteDto>>> autoComplete(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(
                    description = "자동완성 검색 키워드 (최소 2자)",
                    example = "타이"
            )
            @RequestParam @Size(min = MIN_KEYWORD_LENGTH, max = MAX_KEYWORD_LENGTH) String keyword
    ) {
        return ApiResponse.success(SuccessCode.OK, drawerService.autoComplete(userDetails.getId(), keyword));
    }
}
