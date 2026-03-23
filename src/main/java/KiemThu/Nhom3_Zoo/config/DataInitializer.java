package KiemThu.Nhom3_Zoo.config;

import KiemThu.Nhom3_Zoo.entity.User;
import KiemThu.Nhom3_Zoo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Tự động tạo tài khoản Admin khi ứng dụng khởi chạy lần đầu
 */
@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final KiemThu.Nhom3_Zoo.repository.SystemConfigRepository configRepository;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder, KiemThu.Nhom3_Zoo.repository.SystemConfigRepository configRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.configRepository = configRepository;
    }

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

        // Khởi tạo cấu hình giá mặc định
        initializePrice("ELECTRICITY_PRICE", new java.math.BigDecimal("3000"), "Giá điện (VNĐ/kWh)");
        initializePrice("WATER_PRICE", new java.math.BigDecimal("10000"), "Giá nước (VNĐ/m3)");
        initializePrice("SERVICE_FEE_PRICE", new java.math.BigDecimal("50000"), "Phí dịch vụ cơ bản (VNĐ/tháng)");
    }

    private void initializePrice(String key, java.math.BigDecimal value, String desc) {
        if (configRepository.findByConfigKey(key).isEmpty()) {
            KiemThu.Nhom3_Zoo.entity.SystemConfig config = new KiemThu.Nhom3_Zoo.entity.SystemConfig(key, value, desc);
            configRepository.save(config);
            log.info("Khởi tạo cấu hình: {} = {}", key, value);
        }
    }
}
