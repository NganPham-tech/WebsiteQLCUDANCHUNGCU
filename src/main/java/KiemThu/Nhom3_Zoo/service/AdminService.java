package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.*;
import KiemThu.Nhom3_Zoo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final RegistrationRequestRepository registrationRequestRepository;
    private final UserRepository userRepository;
    private final ResidentRepository residentRepository;
    private final ApartmentRepository apartmentRepository;

    public java.util.List<RegistrationRequest> getPendingRegistrations() {
        return registrationRequestRepository.findByStatus("PENDING");
    }

    public long countPendingRegistrations() {
        return registrationRequestRepository.countByStatus("PENDING");
    }


    /**
     * Duyệt yêu cầu đăng ký của cư dân
     * Khi duyệt: Tạo mới Account (User) và Resident
     */
    @Transactional
    public void approveRegistration(Long requestId) {
        // 1. Lấy dữ liệu từ registration_requests
        RegistrationRequest request = registrationRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu đăng ký với ID: " + requestId));

        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("Yêu cầu này đã được xử lý (Trạng thái hiện tại: " + request.getStatus() + ")");
        }

        // 2. Kiểm tra căn hộ căn hộ có tồn tại không
        Apartment apartment = apartmentRepository.findByRoomNumber(request.getRoomNumber())
                .orElseThrow(() -> new RuntimeException("Căn hộ số " + request.getRoomNumber() + " không tồn tại trong hệ thống!"));

        // 2.1 Kiểm tra CCCD đã được sử dụng chưa
        if (residentRepository.findByIdentityCard(request.getIdentityCard()).isPresent()) {
            throw new RuntimeException("Số CCCD " + request.getIdentityCard() + " đã được sử dụng bởi một cư dân khác!");
        }


        // 3. Tạo mới bản ghi trong bảng users (role='RESIDENT')
        User user = new User();
        user.setUsername(request.getPhone());
        user.setPassword(request.getPassword()); // Đã được mã hóa khi submit
        user.setRole("RESIDENT");
        user.setStatus(1);
        user = userRepository.save(user);

        // 4. Tạo mới bản ghi trong bảng residents
        Resident resident = new Resident();
        resident.setFullName(request.getFullName());
        resident.setPhone(request.getPhone());
        resident.setIdentityCard(request.getIdentityCard());
        resident.setApartment(apartment);
        resident.setApartmentNumber(request.getRoomNumber()); // Set thêm trường này để khớp DB
        resident.setUser(user);
        resident.setIsOwner(true);
        residentRepository.save(resident);

        // 5. Cập nhật status của request thành 'APPROVED'
        request.setStatus("APPROVED");
        registrationRequestRepository.save(request);
    }

    /**
     * Từ chối yêu cầu đăng ký
     */
    @Transactional
    public void rejectRegistration(Long requestId) {
        RegistrationRequest request = registrationRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu đăng ký với ID: " + requestId));
        
        request.setStatus("REJECTED");
        registrationRequestRepository.save(request);
    }
}
