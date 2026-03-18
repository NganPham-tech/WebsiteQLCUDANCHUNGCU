package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.Invoice;
import KiemThu.Nhom3_Zoo.entity.Resident;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByResident(Resident resident);

    // Lấy hóa đơn UNPAID mới nhất của cư dân (sắp xếp theo year giảm dần, month giảm dần)
    Optional<Invoice> findFirstByResidentAndStatusOrderByBillingYearDescBillingMonthDesc(
            Resident resident, Invoice.InvoiceStatus status);
}
