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

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status = InvoiceStatus.UNPAID;

    @Column(name = "payment_date")
    private LocalDateTime paymentDate;

    public enum InvoiceType {
        ELECTRICITY, WATER, SERVICE, PARKING
    }

    public enum InvoiceStatus {
        UNPAID, PAID
    }
}
