package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.dto.ApartmentDTO;
import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.exception.CustomException;
import KiemThu.Nhom3_Zoo.repository.ApartmentRepository;
import KiemThu.Nhom3_Zoo.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ApartmentService {

    private final ApartmentRepository apartmentRepository;
    private final ResidentRepository residentRepository;

    public ApartmentService(ApartmentRepository apartmentRepository, ResidentRepository residentRepository) {
        this.apartmentRepository = apartmentRepository;
        this.residentRepository = residentRepository;
    }

    public Page<Apartment> getAllApartments(String search, String building, Pageable pageable) {
        return apartmentRepository.searchByKeyword(search, building, pageable);
    }

    @Transactional
    public Apartment addApartment(ApartmentDTO dto) {
        if (apartmentRepository.existsByRoomNumber(dto.getRoomNumber())) {
            throw new CustomException("Mã phòng này đã tồn tại trong hệ thống");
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
                .orElseThrow(() -> new CustomException("Không tìm thấy căn hộ ID: " + id));
        
        // Không cho phép đổi roomNumber trùng với phòng khác
        if (!apartment.getRoomNumber().equals(dto.getRoomNumber())) {
            if (apartmentRepository.existsByRoomNumber(dto.getRoomNumber())) {
                throw new CustomException("Mã phòng này đã tồn tại trong hệ thống");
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
