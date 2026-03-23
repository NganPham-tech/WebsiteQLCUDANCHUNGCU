package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.Resident;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ResidentRepository extends JpaRepository<Resident, Long> {
    java.util.Optional<Resident> findByPhone(String phone);
    java.util.Optional<Resident> findByIdentityCard(String identityCard);
    boolean existsByApartmentId(Long apartmentId);
    
    org.springframework.data.domain.Page<Resident> findByFullNameContainingIgnoreCaseOrPhoneContainingOrIdentityCardContaining(
        String fullName, String phone, String identityCard, org.springframework.data.domain.Pageable pageable);
}
