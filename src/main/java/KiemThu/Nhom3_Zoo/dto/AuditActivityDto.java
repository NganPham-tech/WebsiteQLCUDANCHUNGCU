package KiemThu.Nhom3_Zoo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Dữ liệu hiển thị một dòng trong mục "Hoạt động gần đây" (Dashboard).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditActivityDto {
    private String adminName;
    private String action;
    private String description;
    /** Ví dụ: 14:30 · 22/03/2026 */
    private String timeFormatted;
    /** Lớp Font Awesome, ví dụ: fas fa-user-check */
    private String icon;
    /**
     * Hậu tố CSS cho {@code .activity-icon} (success | warning | info | danger).
     */
    private String activityType;
}
