package KiemThu.Nhom3_Zoo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity đại diện cho thông tin tài khoản đăng nhập
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(unique = true, nullable = false)
    private String username; // Dùng số điện thoại làm username

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role; // 'ADMIN', 'RESIDENT'

    @Column(nullable = false)
    private Integer status = 1; // 1: Hoạt động, 0: Khóa
}
