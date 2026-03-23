package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    /**
     * LIKE trên username (SĐT) và full_name (cư dân); lọc thêm role / status khi có.
     */
    @Query("""
            SELECT DISTINCT u FROM User u
            LEFT JOIN Resident r ON r.user.id = u.id
            WHERE (:useKeyword = false OR
                   LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(COALESCE(r.fullName, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (COALESCE(:roleFilter, '') = '' OR u.role = :roleFilter)
              AND (:statusFilter IS NULL OR u.status = :statusFilter)
            ORDER BY u.id ASC
            """)
    List<User> searchForAdmin(@Param("useKeyword") boolean useKeyword,
                              @Param("keyword") String keyword,
                              @Param("roleFilter") String roleFilter,
                              @Param("statusFilter") Integer statusFilter);
}
