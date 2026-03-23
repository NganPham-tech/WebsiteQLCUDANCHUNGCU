package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.service.AdminService;
import KiemThu.Nhom3_Zoo.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST API cung cấp số liệu thống kê cho trang Dashboard Admin.
 * Tất cả endpoint đều yêu cầu quyền ADMIN — cư dân không thể truy cập.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DashboardApiController {

    private final AdminService adminService;
    private final AuditLogService auditLogService;

    /**
     * Trả về 4 con số cho 4 thẻ thống kê.
     * Null-safe: mọi giá trị đều được đảm bảo không null, không gây lỗi 500.
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalResidents",    adminService.countTotalResidents());
        stats.put("emptyApartments",   adminService.countEmptyApartments());
        stats.put("occupiedApartments",adminService.countOccupiedApartments());
        stats.put("pendingFeedbacks",  adminService.countPendingFeedbacks());
        stats.put("pendingRegistrations", adminService.countPendingRegistrations());
        BigDecimal unpaid = adminService.sumUnpaidInvoiceAmount();
        stats.put("unpaidAmount", unpaid);
        // Format sẵn để JS hiển thị
        stats.put("unpaidAmountFormatted", formatVnd(unpaid));
        return ResponseEntity.ok(stats);
    }

    /**
     * Trả về dữ liệu cho 2 biểu đồ Chart.js.
     * Biểu đồ tròn: tỷ lệ căn hộ OCCUPIED vs EMPTY.
     * Biểu đồ cột: doanh thu hóa đơn PAID 6 tháng gần nhất.
     */
    @GetMapping("/charts")
    public ResponseEntity<Map<String, Object>> getChartData() {
        Map<String, Object> data = new LinkedHashMap<>();

        // --- Pie chart: Apartment occupancy ---
        long occupied = adminService.countOccupiedApartments();
        long empty    = adminService.countEmptyApartments();
        Map<String, Object> pie = new LinkedHashMap<>();
        pie.put("labels", new String[]{"Đã có người ở", "Còn trống"});
        pie.put("values", new long[]{occupied, empty});
        data.put("apartmentPie", pie);

        // --- Bar chart: Revenue last 6 months ---
        Map<String, BigDecimal> revenue = adminService.getRevenueLastSixMonths();
        Map<String, Object> bar = new LinkedHashMap<>();
        bar.put("labels", revenue.keySet().toArray(new String[0]));
        bar.put("values", revenue.values().stream()
                .map(BigDecimal::doubleValue)
                .toArray(Double[]::new));
        data.put("revenueBar", bar);

        return ResponseEntity.ok(data);
    }

    /**
     * 5 bản ghi nhật ký mới nhất cho khung "Hoạt động gần đây" (Dashboard).
     */
    @GetMapping("/audit/recent")
    public ResponseEntity<Map<String, Object>> getRecentAuditLogs() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("items", auditLogService.findRecentFiveForDashboard());
        return ResponseEntity.ok(body);
    }

    private String formatVnd(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) return "0 VNĐ";
        long val = amount.longValue();
        // Simple grouping: 1,500,000 VNĐ
        return String.format("%,d VNĐ", val).replace(',', '.');
    }
}
