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

import static dev.mps.common.constant.SearchConstants.MIN_KEYWORD_LENGTH;
import static dev.mps.common.constant.SearchConstants.AUTOCOMPLETE_LIMIT;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MedicineQueryService {

    private final MedicineRepository medicineRepository;

    public Page<MedicineListResDto> getMedicines(String keyword, Pageable pageable) {
        String normalized = (keyword == null) ? "" : keyword.trim();

        Page<Medicine> result;

        if (normalized.isEmpty()) {
            result = medicineRepository.findAll(pageable);
        } else if (normalized.length() < MIN_KEYWORD_LENGTH) {
            return Page.empty(pageable);
        } else {
            String escaped = escapeLike(normalized);
            result = medicineRepository.searchByItemName(escaped, pageable);
        }

        return result.map(MedicineListResDto::from);
    }

    public List<AutoCompleteDto> autoComplete(String keyword) {
        String normalized = (keyword == null) ? "" : keyword.trim();
        String escaped = escapeLike(normalized);

        return medicineRepository
                .findMedicineNamesForAutoComplete(escaped, Pageable.ofSize(AUTOCOMPLETE_LIMIT))
                .getContent()
                .stream()
                .map(AutoCompleteDto::from)
                .toList();
    }

    private String escapeLike(String keyword) {
        return keyword
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
