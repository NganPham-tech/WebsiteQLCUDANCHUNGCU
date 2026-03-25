package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.Resident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ResidentRepository extends JpaRepository<Resident, Long> {

    List<Resident> findByResidentStatusOrderByFullNameAsc(Resident.ResidentStatus status);
    java.util.Optional<Resident> findByPhone(String phone);
    java.util.Optional<Resident> findByIdentityCard(String identityCard);
    boolean existsByApartmentId(Long apartmentId);

    org.springframework.data.domain.Page<Resident> findByFullNameContainingIgnoreCaseOrPhoneContainingOrIdentityCardContaining(
            String fullName, String phone, String identityCard, org.springframework.data.domain.Pageable pageable);

    java.util.Optional<Resident> findByUser_Id(Long userId);

    /**
     * Cư dân còn gắn căn và tài khoản đang hoạt động (hoặc chưa có user) — dùng khi chặn OCCUPIED → EMPTY.
     */
    @Query("""
            SELECT COUNT(r) FROM Resident r
            WHERE r.apartment.id = :apartmentId
            AND r.residentStatus = :active
            AND (r.user IS NULL OR r.user.status = 1)
            """)
    long countActiveResidentsForApartment(@Param("apartmentId") Long apartmentId,
                                          @Param("active") Resident.ResidentStatus active);
}
