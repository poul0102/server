package dev.mps.domain.medicine.service;

import dev.mps.domain.medicine.dto.MedicineListResDto;
import dev.mps.domain.medicine.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MedicineQueryService {

    private final MedicineRepository medicineRepository;

    public Page<MedicineListResDto> getMedicines(Pageable pageable) {
        return medicineRepository.findAll(pageable).map(MedicineListResDto::from);
    }
}
