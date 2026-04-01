package KiemThu.Nhom3_Zoo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Nhật ký thao tác admin — map bảng {@code audit_logs}.
 * Nếu bảng DB của bạn dùng tên cột khác, chỉnh {@link Column}.
 */
@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "admin_id")
    private Long adminId;

    @Column(name = "admin_name", nullable = false, length = 255)
    private String adminName;

    @Column(name = "action", nullable = false, length = 100)
    private String action;

    @Column(name = "action_type", length = 100)
    private String actionType;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "severity", length = 50)
    private String severity; // INFO, WARNING, CRITICAL

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public LocalDateTime getTimestamp() {
        return createdAt;
    }

    public AuditLog(String adminName, String action, String actionType, String description, LocalDateTime createdAt) {
        this.adminName = adminName;
        this.action = action;
        this.actionType = actionType != null ? actionType : action;
        this.description = description;
        this.createdAt = createdAt;
        this.severity = "INFO";
    }

    public AuditLog(Long adminId, String adminName, String action, String description, String severity, String ipAddress, LocalDateTime createdAt) {
        this.adminId = adminId;
        this.adminName = adminName != null ? adminName : (adminId != null ? "Admin-" + adminId : "System");
        this.action = action;
        this.actionType = action;
        this.description = description;
        this.severity = severity != null ? severity : "INFO";
        this.ipAddress = ipAddress;
        this.createdAt = createdAt;
    }
}
