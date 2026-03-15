package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    Optional<Announcement> findFirstByOrderByCreatedAtDesc();
}
