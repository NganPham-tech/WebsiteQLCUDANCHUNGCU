package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.dto.AuditActivityDto;
import KiemThu.Nhom3_Zoo.entity.AuditLog;
import KiemThu.Nhom3_Zoo.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm · dd/MM/yyyy", Locale.forLanguageTag("vi-VN"));

    private final AuditLogRepository auditLogRepository;

    /**
     * Ghi nhật ký — có thể gọi từ bất kỳ service/controller nào sau thao tác admin.
     */
    @Transactional
    public void saveLog(String adminName, String action, String description) {
        logAdminAction(adminName, action, description, "INFO", null);
    }

    @Transactional
    public void logAdminAction(String adminName, String action, String description, String severity, String ipAddress) {
        String act = action != null ? action : "UNKNOWN";
        AuditLog log = new AuditLog(
                null,
                adminName != null ? adminName : "System",
                act,
                description,
                severity,
                ipAddress,
                LocalDateTime.now()
        );
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public List<AuditActivityDto> findRecentFiveForDashboard() {
        return auditLogRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(this::toActivityDto)
                .collect(Collectors.toList());
    }

    /**
     * API dành cho quản trị để xem toàn bộ lịch sử
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"));
    }

    private AuditActivityDto toActivityDto(AuditLog log) {
        String time = log.getCreatedAt() != null
                ? log.getCreatedAt().format(TIME_FORMATTER)
                : "";
        return new AuditActivityDto(
                log.getAdminName(),
                log.getAction(),
                log.getDescription(),
                time,
                iconForAction(log.getAction()),
                activityTypeForAction(log.getAction())
        );
    }

    private static String iconForAction(String action) {
        if (action == null) {
            return "fas fa-history";
        }
        return switch (action) {
            case "REGISTRATION_APPROVE" -> "fas fa-user-check";
            case "REGISTRATION_REJECT" -> "fas fa-user-times";
            case "INVOICE_CREATE" -> "fas fa-file-invoice-dollar";
            case "INVOICE_MARK_PAID" -> "fas fa-money-check-alt";
            case "USER_ROLE_UPDATE" -> "fas fa-user-shield";
            case "USER_STATUS_UPDATE" -> "fas fa-toggle-on";
            case "RESIDENT_CHECKOUT" -> "fas fa-door-open";
            case "RESIDENT_ROOM_TRANSFER" -> "fas fa-exchange-alt";
            default -> "fas fa-history";
        };
    }

    /**
     * Khớp với các lớp trong {@code admin.css}: .activity-icon.success | .warning | .info | .danger
     */
    private static String activityTypeForAction(String action) {
        if (action == null) {
            return "info";
        }
        return switch (action) {
            case "REGISTRATION_APPROVE", "INVOICE_MARK_PAID" -> "success";
            case "REGISTRATION_REJECT" -> "warning";
            case "INVOICE_CREATE" -> "info";
            case "USER_ROLE_UPDATE", "USER_STATUS_UPDATE" -> "info";
            case "RESIDENT_CHECKOUT" -> "warning";
            case "RESIDENT_ROOM_TRANSFER" -> "info";
            default -> "info";
        };
    }
}
