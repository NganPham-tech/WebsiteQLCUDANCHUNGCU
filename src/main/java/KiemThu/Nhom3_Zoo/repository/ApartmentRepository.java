package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.Apartment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ApartmentRepository extends JpaRepository<Apartment, Long> {
    boolean existsByRoomNumber(String roomNumber);
    java.util.Optional<Apartment> findByRoomNumber(String roomNumber);
    @org.springframework.data.jpa.repository.Query("SELECT a FROM Apartment a LEFT JOIN Resident r ON a.id = r.apartment.id " +
           "WHERE (:keyword IS NULL OR a.roomNumber LIKE %:keyword% OR r.fullName LIKE %:keyword%) " +
           "AND (:prefix IS NULL OR a.roomNumber LIKE :prefix%)")
    org.springframework.data.domain.Page<Apartment> searchByKeyword(@org.springframework.data.repository.query.Param("keyword") String keyword, 
                                                                 @org.springframework.data.repository.query.Param("prefix") String prefix, 
                                                                 org.springframework.data.domain.Pageable pageable);
    
    long countByStatus(String status);
}
