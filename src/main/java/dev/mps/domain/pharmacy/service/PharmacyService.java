package dev.mps.domain.pharmacy.service;

import dev.mps.domain.pharmacy.dto.PharmacyLocationResDto;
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
}
