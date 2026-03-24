package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.entity.Invoice;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.repository.InvoiceRepository;
import KiemThu.Nhom3_Zoo.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ResidentRepository residentRepository;
    private final ConfigService configService;

    public InvoiceService(InvoiceRepository invoiceRepository, ResidentRepository residentRepository, ConfigService configService) {
        this.invoiceRepository = invoiceRepository;
        this.residentRepository = residentRepository;
        this.configService = configService;
    }

    /**
     * Lấy tất cả hóa đơn (mới nhất trước)
     */
    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAllByOrderByBillingYearDescBillingMonthDesc();
    }

    /**
     * Lọc hóa đơn theo trạng thái
     */
    public List<Invoice> getInvoicesByStatus(Invoice.InvoiceStatus status) {
        return invoiceRepository.findByStatusOrderByBillingYearDescBillingMonthDesc(status);
    }

    /**
     * Lấy hóa đơn của 1 cư dân
     */
    public List<Invoice> getInvoicesByResident(Resident resident) {
        return invoiceRepository.findByResidentOrderByBillingYearDescBillingMonthDesc(resident);
    }

    /**
     * Lấy chi tiết hóa đơn
     */
    public Optional<Invoice> getInvoiceById(Long id) {
        return invoiceRepository.findById(id);
    }

    /**
     * Tạo hóa đơn mới cho căn hộ
     */
    @Transactional
    public Invoice createInvoice(Invoice invoice) {
        // Check trùng hóa đơn
        Optional<Invoice> existing = invoiceRepository.findByApartmentAndBillingMonthAndBillingYear(
                invoice.getApartment(), invoice.getBillingMonth(), invoice.getBillingYear());
        if (existing.isPresent()) {
            throw new RuntimeException("Hóa đơn tháng " + invoice.getBillingMonth() + "/" + invoice.getBillingYear()
                    + " cho căn hộ " + invoice.getApartment().getRoomNumber() + " đã tồn tại!");
        }

        // Tìm resident chính của căn hộ
        Resident resident = residentRepository.findAll().stream()
                .filter(r -> r.getApartment() != null && r.getApartment().getId().equals(invoice.getApartment().getId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cư dân cho căn hộ " + invoice.getApartment().getRoomNumber()));

        invoice.setResident(resident);

        // Lấy giá từ cấu hình hệ thống hiện tại nếu chưa có sẵn
        if (invoice.getElectricityPrice() == null) {
            invoice.setElectricityPrice(configService.getElectricityPrice());
        }
        if (invoice.getWaterPrice() == null) {
            invoice.setWaterPrice(configService.getWaterPrice());
        }
        if (invoice.getServiceFee() == null) {
            invoice.setServiceFee(configService.getServiceFeePrice());
        }

        // Tính tổng tiền
        invoice.calculateAmount();

        return invoiceRepository.save(invoice);
    }

    /**
     * Admin xác nhận đã thu tiền
     */
    @Transactional
    public void markAsPaid(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn với ID: " + invoiceId));

        if (invoice.getStatus() == Invoice.InvoiceStatus.PAID) {
            throw new RuntimeException("Hóa đơn này đã được thanh toán!");
        }

        invoice.setStatus(Invoice.InvoiceStatus.PAID);
        invoice.setPaymentDate(LocalDateTime.now());
        invoiceRepository.save(invoice);
    }

    /**
     * Resident giả lập thanh toán
     */
    @Transactional
    public void payInvoice(Long invoiceId, Resident resident) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn!"));

        // Kiểm tra hóa đơn thuộc về resident này
        if (!invoice.getResident().getId().equals(resident.getId())) {
            throw new RuntimeException("Bạn không có quyền thanh toán hóa đơn này!");
        }

        if (invoice.getStatus() == Invoice.InvoiceStatus.PAID) {
            throw new RuntimeException("Hóa đơn này đã được thanh toán!");
        }

        invoice.setStatus(Invoice.InvoiceStatus.PAID);
        invoice.setPaymentDate(LocalDateTime.now());
        invoiceRepository.save(invoice);
    }
}
