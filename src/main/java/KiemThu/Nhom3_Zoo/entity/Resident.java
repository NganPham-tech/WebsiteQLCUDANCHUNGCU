package KiemThu.Nhom3_Zoo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity đại diện cho thông tin cư dân
 */
@Entity
@Table(name = "residents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Resident {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "resident_id")
    private Long id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String phone;

    @Column(name = "identity_card", unique = true, nullable = false)
    private String identityCard; // CCCD

    @ManyToOne
    @JoinColumn(name = "apartment_id", referencedColumnName = "apartment_id")
    private Apartment apartment; 

    @Column(name = "email")
    private String email;

    @Column(name = "is_owner")
    private Boolean isOwner = true;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", referencedColumnName = "user_id")
    private User user; // Tài khoản đăng nhập tương ứng

    @Column(name = "apartment_number")
    private String apartmentNumber; 
}
