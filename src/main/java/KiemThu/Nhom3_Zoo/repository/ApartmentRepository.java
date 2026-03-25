package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.Apartment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApartmentRepository extends JpaRepository<Apartment, Long> {

    List<Apartment> findByStatusOrderByRoomNumberAsc(String status);
    boolean existsByRoomNumber(String roomNumber);

    /** Số phòng trùng với bản ghi khác (dùng khi đổi room_number). */
    boolean existsByRoomNumberAndIdNot(String roomNumber, Long id);

    java.util.Optional<Apartment> findByRoomNumber(String roomNumber);
    org.springframework.data.domain.Page<Apartment> findByRoomNumberContaining(String roomNumber, org.springframework.data.domain.Pageable pageable);
    org.springframework.data.domain.Page<Apartment> findByRoomNumberStartingWith(String prefix, org.springframework.data.domain.Pageable pageable);
    org.springframework.data.domain.Page<Apartment> findByRoomNumberStartingWithAndRoomNumberContaining(String prefix, String roomNumber, org.springframework.data.domain.Pageable pageable);
    long countByStatus(String status);
    
    @org.springframework.data.jpa.repository.Query("SELECT a FROM Apartment a LEFT JOIN Resident r ON a.id = r.apartment.id " +
            "WHERE (:keyword IS NULL OR a.roomNumber LIKE %:keyword% OR r.fullName LIKE %:keyword%) " +
            "AND (:prefix IS NULL OR a.roomNumber LIKE :prefix%)")
    org.springframework.data.domain.Page<Apartment> searchByKeyword(@org.springframework.data.repository.query.Param("keyword") String keyword,
                                                                    @org.springframework.data.repository.query.Param("prefix") String prefix, 
                                                                    org.springframework.data.domain.Pageable pageable);
}
