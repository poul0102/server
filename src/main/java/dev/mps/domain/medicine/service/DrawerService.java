package dev.mps.domain.medicine.service;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.domain.medicine.dto.AddMedicineReqDto;
import dev.mps.domain.medicine.entity.Drawer;
import dev.mps.domain.medicine.entity.Medicine;
import dev.mps.domain.medicine.entity.MedicineDrawer;
import dev.mps.domain.medicine.repository.MedicineDrawerRepository;
import dev.mps.domain.medicine.repository.MedicineRepository;
import dev.mps.domain.user.entity.User;
import dev.mps.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DrawerService {

    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineDrawerRepository medicineDrawerRepository;

    public void addMedicine(String username, AddMedicineReqDto addMedicineReqDto) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "해당 사용자를 찾을 수 없습니다."));

        Drawer drawer = user.getOrCreateDrawer();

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
}
