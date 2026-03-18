package KiemThu.Nhom3_Zoo.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
@Data
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invoice_id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "apartment_id")
    private Apartment apartment;

    @ManyToOne
    @JoinColumn(name = "resident_id")
    private Resident resident;

    @Column(name = "billing_month", nullable = false)
    private Integer billingMonth;

    @Column(name = "billing_year", nullable = false)
    private Integer billingYear;

    // Điện
    @Column(name = "electricity_old")
    private Integer electricityOld;   // Chỉ số điện cũ

    @Column(name = "electricity_new")
    private Integer electricityNew;   // Chỉ số điện mới

    @Column(name = "electricity_price")
    private BigDecimal electricityPrice; // Đơn giá điện (VNĐ/kWh)

    // Nước
    @Column(name = "water_old")
    private Integer waterOld;         // Chỉ số nước cũ

    @Column(name = "water_new")
    private Integer waterNew;         // Chỉ số nước mới

    @Column(name = "water_price")
    private BigDecimal waterPrice;    // Đơn giá nước (VNĐ/m³)

    // Phí dịch vụ
    @Column(name = "service_fee")
    private BigDecimal serviceFee;

    // Tổng tiền (tự động tính)
    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status = InvoiceStatus.UNPAID;

    @Column(name = "payment_date")
    private LocalDateTime paymentDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    /**
     * Tính tổng tiền hóa đơn
     */
    public void calculateAmount() {
        BigDecimal electricityCost = BigDecimal.ZERO;
        BigDecimal waterCost = BigDecimal.ZERO;
        BigDecimal service = this.serviceFee != null ? this.serviceFee : BigDecimal.ZERO;

        if (electricityOld != null && electricityNew != null && electricityPrice != null) {
            int usage = electricityNew - electricityOld;
            electricityCost = electricityPrice.multiply(BigDecimal.valueOf(Math.max(usage, 0)));
        }
        if (waterOld != null && waterNew != null && waterPrice != null) {
            int usage = waterNew - waterOld;
            waterCost = waterPrice.multiply(BigDecimal.valueOf(Math.max(usage, 0)));
        }

        this.amount = electricityCost.add(waterCost).add(service);
    }

    /**
     * Lượng điện tiêu thụ
     */
    public int getElectricityUsage() {
        if (electricityOld != null && electricityNew != null) {
            return Math.max(electricityNew - electricityOld, 0);
        }
        return 0;
    }

    /**
     * Lượng nước tiêu thụ
     */
    public int getWaterUsage() {
        if (waterOld != null && waterNew != null) {
            return Math.max(waterNew - waterOld, 0);
        }
        return 0;
    }

    /**
     * Thành tiền điện
     */
    public BigDecimal getElectricityCost() {
        if (electricityPrice != null) {
            return electricityPrice.multiply(BigDecimal.valueOf(getElectricityUsage()));
        }
        return BigDecimal.ZERO;
    }

    /**
     * Thành tiền nước
     */
    public BigDecimal getWaterCost() {
        if (waterPrice != null) {
            return waterPrice.multiply(BigDecimal.valueOf(getWaterUsage()));
        }
        return BigDecimal.ZERO;
    }

    public enum InvoiceStatus {
        UNPAID, PAID
    }
}
