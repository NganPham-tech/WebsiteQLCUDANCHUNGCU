package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.dto.ApartmentDTO;
import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.exception.BusinessRuleException;
import KiemThu.Nhom3_Zoo.exception.CustomException;
import KiemThu.Nhom3_Zoo.repository.ApartmentRepository;
import KiemThu.Nhom3_Zoo.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ApartmentService {

    public static final String MSG_OCCUPIED_CANNOT_SET_EMPTY =
            "Căn hộ đang có cư dân cư trú. Vui lòng thực hiện quy trình trả phòng trước khi đổi trạng thái!";
    public static final String MSG_ROOM_EXISTS = "Số phòng này đã tồn tại";

    private final ApartmentRepository apartmentRepository;
    private final ResidentRepository residentRepository;

    public Page<Apartment> getAllApartments(String search, String building, Pageable pageable) {
        boolean hasSearch = search != null && !search.isEmpty();
        boolean hasBuilding = building != null && !building.isEmpty();

        if (hasBuilding && hasSearch) {
            return apartmentRepository.findByRoomNumberStartingWithAndRoomNumberContaining(building, search, pageable);
        } else if (hasBuilding) {
            return apartmentRepository.findByRoomNumberStartingWith(building, pageable);
        } else if (hasSearch) {
            return apartmentRepository.findByRoomNumberContaining(search, pageable);
        }
        return apartmentRepository.findAll(pageable);
    }

    @Transactional
    public Apartment addApartment(ApartmentDTO dto) {
        validateApartmentPayload(dto);

        String room = normalizeRoomNumber(dto.getRoomNumber());
        if (apartmentRepository.existsByRoomNumber(room)) {
            throw new BusinessRuleException(MSG_ROOM_EXISTS);
        }

        Apartment apartment = new Apartment();
        apartment.setRoomNumber(room);
        apartment.setFloor(dto.getFloor());
        apartment.setArea(dto.getArea());
        apartment.setStatus("EMPTY");
        return apartmentRepository.save(apartment);
    }

    @Transactional
    public Apartment updateApartment(Long id, ApartmentDTO dto) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Không tìm thấy căn hộ ID: " + id));

        validateApartmentPayload(dto);

        if (dto.getStatus() == null || dto.getStatus().isBlank()) {
            throw new BusinessRuleException("Trạng thái căn hộ không được để trống.");
        }
        String statusNorm = dto.getStatus().trim().toUpperCase();

        String newRoom = normalizeRoomNumber(dto.getRoomNumber());
        if (!apartment.getRoomNumber().equals(newRoom)) {
            if (apartmentRepository.existsByRoomNumberAndIdNot(newRoom, id)) {
                throw new BusinessRuleException(MSG_ROOM_EXISTS);
            }
        }

        assertOccupiedToEmptyAllowed(apartment, statusNorm);

        apartment.setRoomNumber(newRoom);
        apartment.setFloor(dto.getFloor());
        apartment.setArea(dto.getArea());
        apartment.setStatus(statusNorm);
        return apartmentRepository.save(apartment);
    }

    /**
     * OCCUPIED → EMPTY: chỉ cho phép khi không còn cư dân với tài khoản hoạt động (hoặc chưa gắn user) trên căn này.
     */
    private void assertOccupiedToEmptyAllowed(Apartment current, String statusNormalized) {
        if (!"EMPTY".equals(statusNormalized) && !"OCCUPIED".equals(statusNormalized)) {
            throw new BusinessRuleException("Trạng thái chỉ được phép là EMPTY hoặc OCCUPIED.");
        }

        boolean wasOccupied = "OCCUPIED".equals(current.getStatus());
        if (wasOccupied && "EMPTY".equals(statusNormalized)) {
            long activeResidents = residentRepository.countActiveResidentsForApartment(
                    current.getId(), Resident.ResidentStatus.ACTIVE);

            if (activeResidents > 0) {
                throw new BusinessRuleException(MSG_OCCUPIED_CANNOT_SET_EMPTY);
            }
        }
    }

    /**
     * Diện tích &gt; 0, tầng &gt; 0, số phòng không rỗng.
     */
    private void validateApartmentPayload(ApartmentDTO dto) {
        if (dto.getRoomNumber() == null || dto.getRoomNumber().isBlank()) {
            throw new BusinessRuleException("Số phòng không được để trống.");
        }

        if (dto.getFloor() == null) {
            throw new BusinessRuleException("Tầng không được để trống.");
        }
        if (dto.getFloor() < 1) {
            throw new BusinessRuleException("Tầng phải là số nguyên dương (lớn hơn 0).");
        }

        if (dto.getArea() == null) {
            throw new BusinessRuleException("Diện tích không được để trống.");
        }
        if (dto.getArea().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Diện tích phải là số dương (lớn hơn 0).");
        }
    }

    private static String normalizeRoomNumber(String room) {
        return room == null ? "" : room.trim();
    }

    @Transactional
    public void deleteApartment(Long id) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Không tìm thấy căn hộ ID: " + id));

        if ("OCCUPIED".equals(apartment.getStatus())) {
            throw new CustomException("Không thể xóa căn hộ đang có cư dân!");
        }

        apartmentRepository.delete(apartment);
    }

    public long countTotal() {
        return apartmentRepository.count();
    }

    public long countByStatus(String status) {
        return apartmentRepository.countByStatus(status);
    }
}
