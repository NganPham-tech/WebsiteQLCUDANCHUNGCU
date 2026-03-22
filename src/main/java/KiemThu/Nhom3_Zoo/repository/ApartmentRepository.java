package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.Apartment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ApartmentRepository extends JpaRepository<Apartment, Long> {
    boolean existsByRoomNumber(String roomNumber);
    java.util.Optional<Apartment> findByRoomNumber(String roomNumber);
    org.springframework.data.domain.Page<Apartment> findByRoomNumberContaining(String roomNumber, org.springframework.data.domain.Pageable pageable);
    org.springframework.data.domain.Page<Apartment> findByRoomNumberStartingWith(String prefix, org.springframework.data.domain.Pageable pageable);
    org.springframework.data.domain.Page<Apartment> findByRoomNumberStartingWithAndRoomNumberContaining(String prefix, String roomNumber, org.springframework.data.domain.Pageable pageable);
    long countByStatus(String status);
}
