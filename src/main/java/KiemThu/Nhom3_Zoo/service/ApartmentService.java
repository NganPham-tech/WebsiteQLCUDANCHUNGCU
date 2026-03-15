package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.repository.ApartmentRepository;
import KiemThu.Nhom3_Zoo.repository.ResidentRepository;
import KiemThu.Nhom3_Zoo.dto.ApartmentDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApartmentService {

    private final ApartmentRepository apartmentRepository;
    private final ResidentRepository residentRepository;

    public Page<Apartment> getAllApartments(String search, Pageable pageable) {
        if (search != null && !search.isEmpty()) {
            return apartmentRepository.findByRoomNumberContaining(search, pageable);
        }
        return apartmentRepository.findAll(pageable);
    }

    @Transactional
    public Apartment addApartment(ApartmentDTO dto) {
        if (apartmentRepository.findByRoomNumber(dto.getRoomNumber()).isPresent()) {
            throw new RuntimeException("Số phòng " + dto.getRoomNumber() + " đã tồn tại!");
        }
        Apartment apartment = new Apartment();
        apartment.setRoomNumber(dto.getRoomNumber());
        apartment.setFloor(dto.getFloor());
        apartment.setArea(dto.getArea());
        apartment.setStatus("EMPTY");
        return apartmentRepository.save(apartment);
    }

    @Transactional
    public Apartment updateApartment(Long id, ApartmentDTO dto) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy căn hộ ID: " + id));
        
        // Không cho phép đổi roomNumber trùng với phòng khác
        if (!apartment.getRoomNumber().equals(dto.getRoomNumber())) {
            if (apartmentRepository.findByRoomNumber(dto.getRoomNumber()).isPresent()) {
                throw new RuntimeException("Số phòng " + dto.getRoomNumber() + " đã tồn tại!");
            }
        }

        apartment.setRoomNumber(dto.getRoomNumber());
        apartment.setFloor(dto.getFloor());
        apartment.setArea(dto.getArea());
        apartment.setStatus(dto.getStatus());
        return apartmentRepository.save(apartment);
    }

    @Transactional
    public void deleteApartment(Long id) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy căn hộ ID: " + id));
        
        if (residentRepository.existsByApartmentId(id)) {
            throw new RuntimeException("Không thể xóa căn hộ đang có cư dân sinh sống!");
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
