package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.RegistrationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegistrationRequestRepository extends JpaRepository<RegistrationRequest, Long> {
    java.util.List<RegistrationRequest> findByStatus(String status);
    long countByStatus(String status);
}
