package KiemThu.Nhom3_Zoo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO hứng dữ liệu từ Form đăng ký cư dân
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationRequestDTO {
    
    @NotBlank(message = "Họ tên không được để trống")
    private String fullName;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^0\\d{9}$", message = "Số điện thoại phải đúng 10 số và bắt đầu bằng số 0")
    private String phone;

    @NotBlank(message = "CCCD không được để trống")
    @Pattern(regexp = "^\\d{12}$", message = "CCCD phải đúng 12 số")
    private String identityCard;

    @NotBlank(message = "Số phòng không được để trống")
    private String roomNumber;

    @NotBlank(message = "Mật khẩu không được để trống")
    private String password;

    private String confirmPassword;
}
