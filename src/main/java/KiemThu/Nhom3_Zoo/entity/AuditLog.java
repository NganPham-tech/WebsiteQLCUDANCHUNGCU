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

    @Column(name = "admin_name", nullable = false, length = 255)
    private String adminName;

    @Column(name = "action", nullable = false, length = 100)
    private String action;

    /**
     * Một số schema DB tách {@code action_type} (NOT NULL) — giữ đồng bộ với {@link #action}.
     */
    @Column(name = "action_type", nullable = false, length = 100)
    private String actionType;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public AuditLog(String adminName, String action, String actionType, String description, LocalDateTime createdAt) {
        this.adminName = adminName;
        this.action = action;
        this.actionType = actionType != null ? actionType : action;
        this.description = description;
        this.createdAt = createdAt;
    }
}
