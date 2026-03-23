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
@NoArgsConstructor
@AllArgsConstructor
public class Resident {

    /** Trạng thái cư tại tòa — chỉ hiển thị / trả phòng với ACTIVE. */
    public enum ResidentStatus {
        ACTIVE,
        INACTIVE
    }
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
    private Boolean owner = true;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", referencedColumnName = "user_id")
    private User user; // Tài khoản đăng nhập tương ứng

    @Column(name = "apartment_number")
    private String apartmentNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "resident_status", nullable = false, columnDefinition = "VARCHAR(32) DEFAULT 'ACTIVE'")
    private ResidentStatus residentStatus = ResidentStatus.ACTIVE;

    @PostLoad
    void ensureResidentStatusLoaded() {
        if (residentStatus == null) {
            residentStatus = ResidentStatus.ACTIVE;
        }
    }

    // Manual Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getIdentityCard() { return identityCard; }
    public void setIdentityCard(String identityCard) { this.identityCard = identityCard; }

    public Apartment getApartment() { return apartment; }
    public void setApartment(Apartment apartment) { this.apartment = apartment; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Boolean getOwner() { return owner; }
    public void setOwner(Boolean owner) { this.owner = owner; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getApartmentNumber() { return apartmentNumber; }
    public void setApartmentNumber(String apartmentNumber) { this.apartmentNumber = apartmentNumber; }

    public ResidentStatus getResidentStatus() { return residentStatus; }
    public void setResidentStatus(ResidentStatus residentStatus) { this.residentStatus = residentStatus; }
}
