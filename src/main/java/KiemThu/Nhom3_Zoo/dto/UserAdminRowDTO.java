package KiemThu.Nhom3_Zoo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Một dòng trong bảng quản lý user (Admin).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAdminRowDTO {
    private Long id;
    private String username;
    /** Họ tên từ Resident; nếu không có (vd. tài khoản Admin) thì hiển thị placeholder */
    private String fullName;
    private String role;
    private Integer status;
}
