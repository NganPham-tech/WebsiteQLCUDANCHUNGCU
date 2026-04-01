package KiemThu.Nhom3_Zoo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO dùng để truyền dữ liệu hóa đơn sang InvoicePdfService.
 * Chứa đầy đủ thông tin chi tiết cho từng hạng mục (điện, nước, phí dịch vụ).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceDTO {

    // Thông tin cư dân & căn hộ
    private String residentName;
    private String apartmentCode;
    private String monthYear;            // ví dụ: "Tháng 4/2026"

    // Điện
    private Integer electricityOld;      // Chỉ số cũ (kWh)
    private Integer electricityNew;      // Chỉ số mới (kWh)
    private BigDecimal electricityPrice; // Đơn giá (đồng/kWh)

    // Nước
    private Integer waterOld;            // Chỉ số cũ (m³)
    private Integer waterNew;            // Chỉ số mới (m³)
    private BigDecimal waterPrice;       // Đơn giá (đồng/m³)

    // Phí dịch vụ
    private BigDecimal serviceFee;       // Phí dịch vụ cố định

    // Tổng
    private BigDecimal totalAmount;

    // ───── Backward-compat: field dạng Double (nếu code cũ vẫn dùng) ─────
    /** @deprecated Dùng electricityNew thay thế */
    @Deprecated
    public Double getElectricityIndex() {
        return electricityNew != null ? electricityNew.doubleValue() : null;
    }

    /** @deprecated Dùng waterNew thay thế */
    @Deprecated
    public Double getWaterIndex() {
        return waterNew != null ? waterNew.doubleValue() : null;
    }
}
