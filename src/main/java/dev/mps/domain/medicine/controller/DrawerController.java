package dev.mps.domain.medicine.controller;

import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.common.security.CustomUserDetails;
import dev.mps.domain.medicine.dto.AddMedicineReqDto;
import dev.mps.domain.medicine.dto.AutoCompleteDto;
import dev.mps.domain.medicine.dto.MedicineDrawerResDto;
import dev.mps.domain.medicine.dto.UpdateMedicineReqDto;
import dev.mps.domain.medicine.service.DrawerService;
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

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/drawer")
public class DrawerController {

    private final DrawerService drawerService;

    @PostMapping("/medicines")
    public ResponseEntity<ApiResponse<Void>> addMedicine(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid AddMedicineReqDto addMedicineReqDto
    ) {
        drawerService.addMedicine(userDetails.getId(), addMedicineReqDto);
        return ApiResponse.success(SuccessCode.CREATED, null);
    }

    @GetMapping("/medicines")
    public ResponseEntity<ApiResponse<Page<MedicineDrawerResDto>>> getMyMedicines(
            @AuthenticationPrincipal CustomUserDetails userDetails,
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

    @DeleteMapping("/medicines/{medicineDrawerId}")
    public ResponseEntity<ApiResponse<Void>> deleteMedicine(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long medicineDrawerId
    ) {
        drawerService.deleteMedicine(userDetails.getId(), medicineDrawerId);
        return ApiResponse.success(SuccessCode.DELETED, null);
    }

    @PutMapping("/medicines/{medicineDrawerId}")
    public ResponseEntity<ApiResponse<MedicineDrawerResDto>> updateMedicine(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long medicineDrawerId,
            @RequestBody @Valid UpdateMedicineReqDto updateMedicineReqDto
    ) {
        MedicineDrawerResDto updated = drawerService.updateMedicine(userDetails.getId(), medicineDrawerId, updateMedicineReqDto);
        return ApiResponse.success(SuccessCode.UPDATED, updated);
    }

    @GetMapping("/medicines/autocomplete")
    public ResponseEntity<ApiResponse<List<AutoCompleteDto>>> autoComplete(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam @Size(min = MIN_KEYWORD_LENGTH, max = MAX_KEYWORD_LENGTH) String keyword
    ) {
        return ApiResponse.success(SuccessCode.OK, drawerService.autoComplete(userDetails.getId(), keyword));
    }
}
