package dev.mps.domain.pharmacy.service;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.common.util.BoundingBox;
import dev.mps.common.util.DistanceUtils;
import dev.mps.domain.pharmacy.dto.PharmacyAutoCompleteResDto;
import dev.mps.domain.pharmacy.dto.PharmacyDetailResDto;
import dev.mps.domain.pharmacy.dto.PharmacyLocationResDto;
import dev.mps.domain.pharmacy.entity.Pharmacy;
import dev.mps.domain.pharmacy.repository.PharmacyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import static dev.mps.common.constant.SearchConstants.AUTOCOMPLETE_LIMIT;
import static dev.mps.common.constant.SearchConstants.SEARCH_RESULT_LIMIT;
import static dev.mps.common.constant.SearchConstants.SEARCH_RADIUS_KM;
import static dev.mps.common.util.SearchUtils.escapeLike;
import static dev.mps.common.util.DistanceUtils.calculateDistanceKm;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PharmacyService {

    private final PharmacyRepository pharmacyRepository;

    public List<PharmacyLocationResDto> getPharmacyLocations(
            BigDecimal southLat,
            BigDecimal northLat,
            BigDecimal westLng,
            BigDecimal eastLng
    ) {
        return pharmacyRepository
                .findByMapBounds(southLat, northLat, westLng, eastLng)
                .stream()
                .map(PharmacyLocationResDto::from)
                .toList();
    }

    public PharmacyDetailResDto getPharmacyDetail(Long id) {
        Pharmacy pharmacy = pharmacyRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));

        return PharmacyDetailResDto.from(pharmacy);
    }

    public List<PharmacyLocationResDto> searchPharmacy(
            String keyword,
            BigDecimal userLat,
            BigDecimal userLng
    ) {
        String normalized = (keyword == null) ? "" : keyword.trim();

        if (normalized.isEmpty()) {
            return List.of();
        }

        String escaped = escapeLike(normalized);

        if (userLat == null || userLng == null) {
            return pharmacyRepository
                    .searchPharmacy(escaped, Pageable.ofSize(SEARCH_RESULT_LIMIT))
                    .stream()
                    .map(PharmacyLocationResDto::from)
                    .toList();
        }

        double lat = userLat.doubleValue();
        double lng = userLng.doubleValue();

        BoundingBox box = DistanceUtils.createBoundingBox(lat, lng, SEARCH_RADIUS_KM);

        List<Pharmacy> pharmacies =
                pharmacyRepository.searchPharmacyInBox(
                        escaped,
                        BigDecimal.valueOf(box.southLat()),
                        BigDecimal.valueOf(box.northLat()),
                        BigDecimal.valueOf(box.westLng()),
                        BigDecimal.valueOf(box.eastLng()),
                        Pageable.ofSize(SEARCH_RESULT_LIMIT * 5)
                );

        return pharmacies
                .stream()
                .map(pharmacy -> {
                    if (pharmacy.getX() == null || pharmacy.getY() == null) {
                        return PharmacyLocationResDto.from(pharmacy);
                    }

                    double distanceKm = calculateDistanceKm(lat, lng, pharmacy.getY().doubleValue(), pharmacy.getX().doubleValue());
                    double rounded = Math.round(distanceKm * 100) / 100.0;

                    return PharmacyLocationResDto.from(pharmacy, rounded);
                })
                .sorted(Comparator.comparing(PharmacyLocationResDto::distanceKm, Comparator.nullsLast(Double::compareTo)))
                .limit(SEARCH_RESULT_LIMIT)
                .toList();
    }

    public List<PharmacyAutoCompleteResDto> autoComplete(String keyword) {
        String normalized = (keyword == null) ? "" : keyword.trim();
        String escaped = escapeLike(normalized);

        return pharmacyRepository
                .findPharmaciesForAutoComplete(escaped, Pageable.ofSize(AUTOCOMPLETE_LIMIT))
                .stream()
                .map(PharmacyAutoCompleteResDto::from)
                .toList();
    }
}
