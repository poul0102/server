package dev.mps.domain.medicine.service;

import dev.mps.domain.medicine.dto.AutoCompleteDto;
import dev.mps.domain.medicine.dto.MedicineListResDto;
import dev.mps.domain.medicine.entity.Medicine;
import dev.mps.domain.medicine.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MedicineQueryService {

    private final MedicineRepository medicineRepository;

    private static final int MIN_KEYWORD_LENGTH = 2;

    public Page<MedicineListResDto> getMedicines(String keyword, Pageable pageable) {
        String normalized = (keyword == null) ? "" : keyword.trim();

        Page<Medicine> result;

        if (normalized.isEmpty()) {
            result = medicineRepository.findAll(pageable);
        } else if (normalized.length() < MIN_KEYWORD_LENGTH) {
            return Page.empty(pageable);
        } else {
            result = medicineRepository.findByItemNameContainingIgnoreCase(normalized, pageable);
        }

        return result.map(MedicineListResDto::from);
    }

    public List<AutoCompleteDto> autoComplete(String keyword) {
        String normalized = (keyword == null) ? "" : keyword.trim();

        if (normalized.length() < MIN_KEYWORD_LENGTH) {
            return List.of();
        }

        return medicineRepository
                .findMedicineNamesForAutoComplete(normalized, Pageable.ofSize(10))
                .getContent()
                .stream()
                .map(AutoCompleteDto::from)
                .toList();
    }
}
