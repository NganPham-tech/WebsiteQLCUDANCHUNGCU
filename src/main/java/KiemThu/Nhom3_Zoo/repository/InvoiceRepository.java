package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.entity.Invoice;
import KiemThu.Nhom3_Zoo.entity.Resident;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    // Tất cả hóa đơn sắp xếp mới nhất
    List<Invoice> findAllByOrderByBillingYearDescBillingMonthDesc();

    // Lọc theo trạng thái
    List<Invoice> findByStatusOrderByBillingYearDescBillingMonthDesc(Invoice.InvoiceStatus status);

    // Hóa đơn của 1 cư dân
    List<Invoice> findByResidentOrderByBillingYearDescBillingMonthDesc(Resident resident);

    // Check trùng hóa đơn cho 1 căn hộ trong 1 tháng
    Optional<Invoice> findByApartmentAndBillingMonthAndBillingYear(Apartment apartment, Integer billingMonth, Integer billingYear);

    // Lấy hóa đơn UNPAID mới nhất của cư dân
    Optional<Invoice> findFirstByResidentAndStatusOrderByBillingYearDescBillingMonthDesc(
            Resident resident, Invoice.InvoiceStatus status);

    List<Invoice> findByResident(Resident resident);
}
