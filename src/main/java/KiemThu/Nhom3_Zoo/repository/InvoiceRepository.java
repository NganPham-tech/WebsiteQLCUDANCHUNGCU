package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.entity.Invoice;
import KiemThu.Nhom3_Zoo.entity.Resident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findAllByOrderByBillingYearDescBillingMonthDesc();

    List<Invoice> findByStatusOrderByBillingYearDescBillingMonthDesc(Invoice.InvoiceStatus status);

    List<Invoice> findByResidentOrderByBillingYearDescBillingMonthDesc(Resident resident);

    Optional<Invoice> findByApartmentAndBillingMonthAndBillingYear(Apartment apartment, Integer billingMonth, Integer billingYear);
    
    Optional<Invoice> findFirstByApartmentOrderByBillingYearDescBillingMonthDesc(Apartment apartment);

    Optional<Invoice> findFirstByResidentAndStatusOrderByBillingYearDescBillingMonthDesc(
            Resident resident, Invoice.InvoiceStatus status);

    List<Invoice> findByResident(Resident resident);

    boolean existsByResidentAndStatus(Resident resident, Invoice.InvoiceStatus status);

    long countByStatus(Invoice.InvoiceStatus status);

    /** Tổng doanh thu (PAID) theo từng tháng/năm cụ thể */
    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Invoice i " +
           "WHERE i.status = 'PAID' AND i.billingMonth = :month AND i.billingYear = :year")
    BigDecimal sumPaidByMonthAndYear(@Param("month") int month, @Param("year") int year);

    /** Tổng số tiền chưa thanh toán */
    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Invoice i WHERE i.status = 'UNPAID'")
    BigDecimal sumUnpaidAmount();
}
