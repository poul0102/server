package dev.mps.domain.medicine.service;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.domain.medicine.dto.MedicineDetailResDto;
import dev.mps.domain.medicine.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class MedicineDetailService {

    private final MedicineRepository medicineRepository;

    public MedicineDetailResDto getMedicine(Long id) {
        return medicineRepository.findById(id)
                .map(MedicineDetailResDto::from)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));
    }

    public MedicineDetailResDto getMedicineByItemSeq(String itemSeq) {
        return medicineRepository.findByItemSeq(itemSeq)
                .map(MedicineDetailResDto::from)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));
    }
}
