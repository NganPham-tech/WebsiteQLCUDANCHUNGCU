package KiemThu.Nhom3_Zoo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO chứa thông tin đăng ký cư dân
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    private String fullName;
    private String phone;
    private String identityCard; // CCCD
    private String apartmentNumber;
    private String password;
    private String confirmPassword;
}
