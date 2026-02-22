package dev.mps.domain.pharmacy.service;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.domain.pharmacy.dto.PharmacyDetailResDto;
import dev.mps.domain.pharmacy.dto.PharmacyLocationResDto;
import dev.mps.domain.pharmacy.entity.Pharmacy;
import dev.mps.domain.pharmacy.repository.PharmacyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PharmacyService {

    private final PharmacyRepository pharmacyRepository;

    public List<PharmacyLocationResDto> getPharmacyLocations() {
        return pharmacyRepository.findAll()
                .stream()
                .map(PharmacyLocationResDto::from)
                .toList();
    }

    public PharmacyDetailResDto getPharmacyDetail(Long id) {
        Pharmacy pharmacy = pharmacyRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        return PharmacyDetailResDto.from(pharmacy);
    }

    public PharmacyLocationResDto searchPharmacies(String keyword) {
        String normalized = (keyword == null) ? "" : keyword.trim();

        Pharmacy pharmacy = pharmacyRepository.findByNameIgnoreCase(normalized)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "검색 결과가 없습니다."));

        return PharmacyLocationResDto.from(pharmacy);
    }
}
