package KiemThu.Nhom3_Zoo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
    @Pattern(regexp = "^(03|05|07|08|09)\\d{8}$", message = "Số điện thoại Việt Nam không hợp lệ (phải 10 số, bắt đầu bằng 03, 05, 07, 08, 09)")
    private String phone;

    @NotBlank(message = "CCCD không được để trống")
    @Pattern(regexp = "^\\d{12}$", message = "CCCD phải đúng 12 số")
    private String identityCard;

    @NotBlank(message = "Số phòng không được để trống")
    private String roomNumber;

    @NotBlank(message = "Mật khẩu không được để trống")
    @Size(min = 8, message = "Mật khẩu phải có ít nhất 8 ký tự")
    @Pattern(regexp = ".*[A-Z].*", message = "Mật khẩu thiếu chữ hoa")
    @Pattern(regexp = ".*[a-z].*", message = "Mật khẩu thiếu chữ thường")
    @Pattern(regexp = ".*\\d.*", message = "Mật khẩu thiếu chữ số")
    @Pattern(regexp = ".*[@#$%!%].*", message = "Mật khẩu thiếu ký tự đặc biệt (@, #, $, !, %)")
    private String password;

    private String confirmPassword;
}
