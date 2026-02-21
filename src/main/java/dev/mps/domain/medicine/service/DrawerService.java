package dev.mps.domain.medicine.service;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.domain.medicine.dto.AddMedicineReqDto;
import dev.mps.domain.medicine.dto.AutoCompleteDto;
import dev.mps.domain.medicine.dto.MedicineDrawerResDto;
import dev.mps.domain.medicine.dto.UpdateMedicineReqDto;
import dev.mps.domain.medicine.entity.Drawer;
import dev.mps.domain.medicine.entity.Medicine;
import dev.mps.domain.medicine.entity.MedicineDrawer;
import dev.mps.domain.medicine.repository.MedicineDrawerRepository;
import dev.mps.domain.medicine.repository.MedicineRepository;
import dev.mps.domain.user.entity.User;
import dev.mps.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static dev.mps.common.constant.SearchConstants.MIN_KEYWORD_LENGTH;
import static dev.mps.common.constant.SearchConstants.AUTOCOMPLETE_LIMIT;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DrawerService {

    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineDrawerRepository medicineDrawerRepository;

    public void addMedicine(String username, AddMedicineReqDto addMedicineReqDto) {
        Drawer drawer = getDrawerByUsername(username);

        Medicine medicine = medicineRepository.findByItemSeq(addMedicineReqDto.itemSeq())
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "해당 약품을 찾을 수 없습니다."));

        Optional<MedicineDrawer> existingMedicine = medicineDrawerRepository.findByDrawerAndMedicineAndExpirationDate(drawer, medicine, addMedicineReqDto.expirationDate());

        existingMedicine.ifPresentOrElse(
                existing -> existing.addQuantity(addMedicineReqDto.quantity()),
                () -> {
                    MedicineDrawer medicineDrawer = MedicineDrawer.builder()
                            .medicine(medicine)
                            .expirationDate(addMedicineReqDto.expirationDate())
                            .quantity(addMedicineReqDto.quantity())
                            .build();

                    drawer.addMedicine(medicineDrawer);
                }
        );
    }

    @Transactional(readOnly = true)
    public Page<MedicineDrawerResDto> getMedicines(String username, String keyword, Pageable pageable) {
        Drawer drawer = getDrawerByUsername(username);

        String normalized = (keyword == null) ? "" : keyword.trim();

        Page<MedicineDrawer> result;

        if (normalized.isEmpty()) {
            result = medicineDrawerRepository.findByDrawerOrderByExpirationDateAsc(drawer, pageable);
        } else if (normalized.length() < MIN_KEYWORD_LENGTH) {
            return Page.empty(pageable);
        } else {
            String escaped = escapeLike(normalized);
            result = medicineDrawerRepository.searchByDrawerAndItemName(drawer, escaped, pageable);
        }

        return result.map(MedicineDrawerResDto::from);
    }

    @Transactional
    public void deleteMedicine(String username, Long medicineDrawerId) {
        Drawer drawer = getDrawerByUsername(username);
        MedicineDrawer medicineDrawer = getValidatedMedicineDrawer(drawer, medicineDrawerId);

        drawer.removeMedicine(medicineDrawer);
    }

    @Transactional
    public MedicineDrawerResDto updateMedicine(String username, Long medicineDrawerId, UpdateMedicineReqDto updateMedicineReqDto) {
        Drawer drawer = getDrawerByUsername(username);
        MedicineDrawer medicineDrawer = getValidatedMedicineDrawer(drawer, medicineDrawerId);

        medicineDrawer.update(
                updateMedicineReqDto.expirationDate(),
                updateMedicineReqDto.quantity()
        );

        return MedicineDrawerResDto.from(medicineDrawer);
    }

    @Transactional(readOnly = true)
    public List<AutoCompleteDto> autoComplete(String username, String keyword) {
        Drawer drawer = getDrawerByUsername(username);

        String normalized = (keyword == null) ? "" : keyword.trim();
        String escaped = escapeLike(normalized);

        return medicineDrawerRepository
                .findDistinctMedicineNamesForAutoComplete(drawer, escaped, Pageable.ofSize(AUTOCOMPLETE_LIMIT))
                .getContent()
                .stream()
                .map(AutoCompleteDto::from)
                .toList();
    }

    private Drawer getDrawerByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "해당 사용자를 찾을 수 없습니다."));

        Drawer drawer = user.getDrawer();
        if (drawer == null) {
            throw new CustomException(ErrorCode.ENTITY_NOT_FOUND, "사용자의 약품 서랍을 찾을 수 없습니다.");
        }

        return drawer;
    }

    private MedicineDrawer getValidatedMedicineDrawer(Drawer drawer, Long id) {
        return medicineDrawerRepository.findByIdAndDrawer(id, drawer)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "해당 약품을 찾을 수 없습니다."));
    }

    private String escapeLike(String keyword) {
        return keyword
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
