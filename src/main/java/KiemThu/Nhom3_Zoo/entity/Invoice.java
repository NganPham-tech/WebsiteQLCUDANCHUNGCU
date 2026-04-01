package KiemThu.Nhom3_Zoo.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "invoices")
@SQLRestriction("is_deleted = false")
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invoice_id")
    private Long id;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

    @ManyToOne
    @JoinColumn(name = "apartment_id")
    private Apartment apartment;

    @ManyToOne
    @JoinColumn(name = "resident_id")
    private Resident resident;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvoiceType type; // ELECTRICITY, WATER, SERVICE, PARKING

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(name = "billing_month", nullable = false)
    private Integer billingMonth;

    @Column(name = "billing_year", nullable = false)
    private Integer billingYear;

    // Điện
    @Column(name = "electricity_old")
    private Integer electricityOld;

    @Column(name = "electricity_new")
    private Integer electricityNew;

    @Column(name = "electricity_price")
    private BigDecimal electricityPrice;

    // Nước
    @Column(name = "water_old")
    private Integer waterOld;

    @Column(name = "water_new")
    private Integer waterNew;

    @Column(name = "water_price")
    private BigDecimal waterPrice;

    // Phí dịch vụ
    @Column(name = "service_fee")
    private BigDecimal serviceFee;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status = InvoiceStatus.UNPAID;

    @Column(name = "payment_date")
    private LocalDateTime paymentDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Invoice() {}

    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean isDeleted) { this.isDeleted = isDeleted; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Apartment getApartment() { return apartment; }
    public void setApartment(Apartment apartment) { this.apartment = apartment; }
    public Resident getResident() { return resident; }
    public void setResident(Resident resident) { this.resident = resident; }
    public InvoiceType getType() { return type; }
    public void setType(InvoiceType type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Integer getBillingMonth() { return billingMonth; }
    public void setBillingMonth(Integer billingMonth) { this.billingMonth = billingMonth; }
    public Integer getBillingYear() { return billingYear; }
    public void setBillingYear(Integer billingYear) { this.billingYear = billingYear; }
    public Integer getElectricityOld() { return electricityOld; }
    public void setElectricityOld(Integer electricityOld) { this.electricityOld = electricityOld; }
    public Integer getElectricityNew() { return electricityNew; }
    public void setElectricityNew(Integer electricityNew) { this.electricityNew = electricityNew; }
    public BigDecimal getElectricityPrice() { return electricityPrice; }
    public void setElectricityPrice(BigDecimal electricityPrice) { this.electricityPrice = electricityPrice; }
    public Integer getWaterOld() { return waterOld; }
    public void setWaterOld(Integer waterOld) { this.waterOld = waterOld; }
    public Integer getWaterNew() { return waterNew; }
    public void setWaterNew(Integer waterNew) { this.waterNew = waterNew; }
    public BigDecimal getWaterPrice() { return waterPrice; }
    public void setWaterPrice(BigDecimal waterPrice) { this.waterPrice = waterPrice; }
    public BigDecimal getServiceFee() { return serviceFee; }
    public void setServiceFee(BigDecimal serviceFee) { this.serviceFee = serviceFee; }
    public InvoiceStatus getStatus() { return status; }
    public void setStatus(InvoiceStatus status) { this.status = status; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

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

    public int getElectricityUsage() {
        if (electricityOld != null && electricityNew != null) {
            return Math.max(electricityNew - electricityOld, 0);
        }
        return 0;
    }

    public int getWaterUsage() {
        if (waterOld != null && waterNew != null) {
            return Math.max(waterNew - waterOld, 0);
        }
        return 0;
    }

    public BigDecimal getElectricityCost() {
        if (electricityPrice != null) {
            return electricityPrice.multiply(BigDecimal.valueOf(getElectricityUsage()));
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal getWaterCost() {
        if (waterPrice != null) {
            return waterPrice.multiply(BigDecimal.valueOf(getWaterUsage()));
        }
        return BigDecimal.ZERO;
    }

    public enum InvoiceType {
        ELECTRICITY, WATER, SERVICE, PARKING
    }

    public enum InvoiceStatus {
        UNPAID, PAID
    }
}
