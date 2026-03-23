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

    public RegistrationRequestDTO() {}

    public RegistrationRequestDTO(String fullName, String phone, String identityCard, String roomNumber, String password, String confirmPassword) {
        this.fullName = fullName;
        this.phone = phone;
        this.identityCard = identityCard;
        this.roomNumber = roomNumber;
        this.password = password;
        this.confirmPassword = confirmPassword;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getIdentityCard() { return identityCard; }
    public void setIdentityCard(String identityCard) { this.identityCard = identityCard; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
