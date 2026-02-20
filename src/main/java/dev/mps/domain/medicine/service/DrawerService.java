package dev.mps.domain.medicine.service;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.domain.medicine.dto.AddMedicineReqDto;
import dev.mps.domain.medicine.dto.MedicineDrawerResDto;
import dev.mps.domain.medicine.dto.UpdateMedicineReqDto;
import dev.mps.domain.medicine.entity.Drawer;
import dev.mps.domain.medicine.entity.Medicine;
import dev.mps.domain.medicine.entity.MedicineDrawer;
import dev.mps.domain.medicine.repository.DrawerRepository;
import dev.mps.domain.medicine.repository.MedicineDrawerRepository;
import dev.mps.domain.medicine.repository.MedicineRepository;
import dev.mps.domain.user.entity.User;
import dev.mps.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DrawerService {

    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;
    private final DrawerRepository drawerRepository;
    private final MedicineDrawerRepository medicineDrawerRepository;

    public void addMedicine(String username, AddMedicineReqDto addMedicineReqDto) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "해당 사용자를 찾을 수 없습니다."));

        Drawer drawer = getOrCreateDrawer(user);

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
    public List<MedicineDrawerResDto> getMedicines(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "해당 사용자를 찾을 수 없습니다."));

        Drawer drawer = getOrCreateDrawer(user);

        return drawer.getMedicineDrawers().stream()
                .sorted(Comparator.comparing(MedicineDrawer::getExpirationDate))
                .map(MedicineDrawerResDto::from)
                .toList();
    }

    @Transactional
    public void deleteMedicine(String username, Long medicineDrawerId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "해당 사용자를 찾을 수 없습니다."));

        Drawer drawer = getOrCreateDrawer(user);

        MedicineDrawer medicineDrawer = medicineDrawerRepository.findById(medicineDrawerId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "해당 약품을 찾을 수 없습니다."));

        if (!medicineDrawer.getDrawer().getId().equals(drawer.getId())) {
            throw new CustomException(ErrorCode.INVALID_REQUEST, "해당 약품을 보유하고 있지 않습니다.");
        }

        drawer.getMedicineDrawers().remove(medicineDrawer);
        medicineDrawerRepository.delete(medicineDrawer);
    }

    @Transactional
    public MedicineDrawerResDto updateMedicine(String username, Long medicineDrawerId, UpdateMedicineReqDto updateMedicineReqDto) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "해당 사용자를 찾을 수 없습니다."));

        Drawer drawer = getOrCreateDrawer(user);

        MedicineDrawer medicineDrawer = medicineDrawerRepository.findById(medicineDrawerId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "해당 약품을 찾을 수 없습니다."));

        if (!medicineDrawer.getDrawer().getId().equals(drawer.getId())) {
            throw new CustomException(ErrorCode.INVALID_REQUEST, "해당 약품을 보유하고 있지 않습니다.");
        }

        medicineDrawer.setExpirationDate(updateMedicineReqDto.expirationDate());
        medicineDrawer.setQuantity(updateMedicineReqDto.quantity());

        return MedicineDrawerResDto.from(medicineDrawer);
    }

    private Drawer getOrCreateDrawer(User user) {
        if (user.getDrawer() == null) {
            Drawer drawer = Drawer.create();
            user.assignDrawer(drawer);
            drawerRepository.save(drawer);
        }

        return user.getDrawer();
    }
}
