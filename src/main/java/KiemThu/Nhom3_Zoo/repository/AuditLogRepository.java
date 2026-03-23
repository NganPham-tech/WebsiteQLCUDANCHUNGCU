package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findTop5ByOrderByCreatedAtDesc();
}
