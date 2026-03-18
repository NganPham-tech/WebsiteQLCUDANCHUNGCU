package KiemThu.Nhom3_Zoo.config;

import KiemThu.Nhom3_Zoo.entity.User;
import KiemThu.Nhom3_Zoo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Tự động tạo tài khoản Admin khi ứng dụng khởi chạy lần đầu
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        String adminPhone = "0987654321";
        
        // Kiểm tra xem đã có admin chưa
        if (userRepository.findByUsername(adminPhone).isEmpty()) {
            User admin = new User();
            admin.setUsername(adminPhone);
            admin.setPassword(passwordEncoder.encode("admin123")); // Mã hóa mật khẩu
            admin.setRole("ADMIN");
            admin.setStatus(1); // Active
            
            userRepository.save(admin);
            
            log.info("--------------------------------------------------");
            log.info("Tài khoản Admin đã sẵn sàng: {} / admin123", adminPhone);
            log.info("--------------------------------------------------");
        } else {
            log.info("Tài khoản Admin đã tồn tại. Bỏ qua khởi tạo.");
        }
    }
}
