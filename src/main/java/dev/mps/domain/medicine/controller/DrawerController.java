package dev.mps.domain.medicine.controller;

import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.domain.medicine.dto.AddMedicineReqDto;
import dev.mps.domain.medicine.dto.MedicineDrawerResDto;
import dev.mps.domain.medicine.dto.UpdateMedicineReqDto;
import dev.mps.domain.medicine.service.DrawerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/drawer")
public class DrawerController {

    private final DrawerService drawerService;

    @PostMapping("/medicines")
    public ResponseEntity<ApiResponse<Void>> addMedicine(
            @AuthenticationPrincipal String username,
            @RequestBody @Valid AddMedicineReqDto addMedicineReqDto
    ) {
        drawerService.addMedicine(username, addMedicineReqDto);
        return ApiResponse.success(SuccessCode.CREATED, null);
    }

    @GetMapping("/medicines")
    public ResponseEntity<ApiResponse<List<MedicineDrawerResDto>>> getMyMedicines(
            @AuthenticationPrincipal String username
    ) {
        List<MedicineDrawerResDto> medicines = drawerService.getMedicines(username);
        return ApiResponse.success(SuccessCode.OK, medicines);
    }

    @DeleteMapping("/medicines/{medicineDrawerId}")
    public ResponseEntity<ApiResponse<Void>> deleteMedicine(
            @AuthenticationPrincipal String username,
            @PathVariable Long medicineDrawerId
    ) {
        drawerService.deleteMedicine(username, medicineDrawerId);
        return ApiResponse.success(SuccessCode.DELETED, null);
    }

    @PutMapping("/medicines/{medicineDrawerId}")
    public ResponseEntity<ApiResponse<MedicineDrawerResDto>> updateMedicine(
            @AuthenticationPrincipal String username,
            @PathVariable Long medicineDrawerId,
            @RequestBody @Valid UpdateMedicineReqDto updateMedicineReqDto
    ) {
        MedicineDrawerResDto updated = drawerService.updateMedicine(username, medicineDrawerId, updateMedicineReqDto);
        return ApiResponse.success(SuccessCode.UPDATED, updated);
    }
}
