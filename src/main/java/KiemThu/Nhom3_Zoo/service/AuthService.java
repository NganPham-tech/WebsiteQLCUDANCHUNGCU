package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.dto.RegisterRequest;
import KiemThu.Nhom3_Zoo.dto.RegistrationRequestDTO;
import KiemThu.Nhom3_Zoo.entity.*;
import KiemThu.Nhom3_Zoo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Service xử lý các logic liên quan đến xác thực và đăng ký cư dân
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final ResidentRepository residentRepository;
    private final ApartmentRepository apartmentRepository;
    private final RegistrationRequestRepository registrationRequestRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       ResidentRepository residentRepository,
                       ApartmentRepository apartmentRepository,
                       RegistrationRequestRepository registrationRequestRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.residentRepository = residentRepository;
        this.apartmentRepository = apartmentRepository;
        this.registrationRequestRepository = registrationRequestRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void submitRegistration(RegistrationRequestDTO dto) {
        // Kiểm tra mật khẩu xác nhận
        if (dto.getConfirmPassword() != null && !dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new RuntimeException("Mật khẩu xác nhận không khớp!");
        }

        // Kiểm tra số điện thoại đã tồn tại trong users chưa
        if (userRepository.findByUsername(dto.getPhone()).isPresent()) {
            throw new RuntimeException("Số điện thoại này đã được sử dụng bởi một tài khoản khác!");
        }

        RegistrationRequest request = new RegistrationRequest();
        request.setFullName(dto.getFullName());
        request.setPhone(dto.getPhone());
        request.setIdentityCard(dto.getIdentityCard());
        request.setRoomNumber(dto.getRoomNumber());
        request.setPassword(passwordEncoder.encode(dto.getPassword())); // Mã hóa mật khẩu ngay khi lưu yêu cầu
        request.setStatus("PENDING");
        
        registrationRequestRepository.save(request);
    }
}
