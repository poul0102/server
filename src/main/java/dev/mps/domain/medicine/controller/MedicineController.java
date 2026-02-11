package dev.mps.domain.medicine.controller;

import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.domain.medicine.dto.MedicineDetailResDto;
import dev.mps.domain.medicine.dto.MedicineListResDto;
import dev.mps.domain.medicine.entity.Medicine;
import dev.mps.domain.medicine.service.MedicineDetailService;
import dev.mps.domain.medicine.service.MedicineQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medicines")
public class MedicineController {

    private final MedicineQueryService medicineQueryService;
    private final MedicineDetailService medicineDetailService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<MedicineListResDto>>> getMedicines(
            @PageableDefault(
                    size = 20,
                    sort = Medicine.ID_FIELD,
                    direction = Sort.Direction.ASC
            )Pageable pageable
    ) {
        return ApiResponse.success(
                SuccessCode.OK,
                medicineQueryService.getMedicines(pageable)
        );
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
}
