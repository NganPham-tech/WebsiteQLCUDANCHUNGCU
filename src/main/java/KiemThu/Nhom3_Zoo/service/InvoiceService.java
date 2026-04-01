package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.entity.Invoice;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.repository.ApartmentRepository;
import KiemThu.Nhom3_Zoo.repository.InvoiceRepository;
import KiemThu.Nhom3_Zoo.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ResidentRepository residentRepository;
    private final ConfigService configService;
    private final ApartmentRepository apartmentRepository;

    public InvoiceService(InvoiceRepository invoiceRepository, ResidentRepository residentRepository, ConfigService configService, ApartmentRepository apartmentRepository) {
        this.invoiceRepository = invoiceRepository;
        this.residentRepository = residentRepository;
        this.configService = configService;
        this.apartmentRepository = apartmentRepository;
    }
    /**
     * Lấy chỉ số mới nhất (điện, nước) của căn hộ
     */
    public Map<String, Integer> getLatestIndicesByApartment(Long apartmentId) {
        Map<String, Integer> result = new HashMap<>();
        result.put("electricityOld", 0);
        result.put("waterOld", 0);

        apartmentRepository.findById(apartmentId).ifPresent(apartment -> {
            invoiceRepository.findFirstByApartmentOrderByBillingYearDescBillingMonthDesc(apartment)
                    .ifPresent(lastInvoice -> {
                        result.put("electricityOld", lastInvoice.getElectricityNew() != null ? lastInvoice.getElectricityNew() : 0);
                        result.put("waterOld", lastInvoice.getWaterNew() != null ? lastInvoice.getWaterNew() : 0);
                    });
        });

        return result;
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
        if (invoice.getType() == null) {
            invoice.setType(Invoice.InvoiceType.SERVICE);
        }

        // 1. Validation
        if (invoice.getElectricityPrice() != null && invoice.getElectricityPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Đơn giá điện phải là số dương!");
        }
        if (invoice.getWaterPrice() != null && invoice.getWaterPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Đơn giá nước phải là số dương!");
        }
        if (invoice.getServiceFee() != null && invoice.getServiceFee().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Phí dịch vụ phải là số dương!");
        }

        if (invoice.getElectricityOld() != null && invoice.getElectricityNew() != null) {
            if (invoice.getElectricityNew() < invoice.getElectricityOld()) {
                throw new RuntimeException("Chỉ số điện mới phải lớn hơn hoặc bằng chỉ số cũ!");
            }
        }
        if (invoice.getWaterOld() != null && invoice.getWaterNew() != null) {
            if (invoice.getWaterNew() < invoice.getWaterOld()) {
                throw new RuntimeException("Chỉ số nước mới phải lớn hơn hoặc bằng chỉ số cũ!");
            }
        }

        // 2. Check trùng hóa đơn
        Optional<Invoice> existing = invoiceRepository.findByApartmentAndBillingMonthAndBillingYear(
                invoice.getApartment(), invoice.getBillingMonth(), invoice.getBillingYear());
        if (existing.isPresent()) {
            throw new RuntimeException("Hóa đơn tháng " + invoice.getBillingMonth() + "/" + invoice.getBillingYear()
                    + " cho căn hộ " + invoice.getApartment().getRoomNumber() + " đã tồn tại!");
        }

        // 3. Tìm resident chính của căn hộ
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

        // 4. Tính tổng tiền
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

    /**
     * Cập nhật hóa đơn
     */
    @Transactional
    public Invoice updateInvoice(Long id, Invoice updatedInvoice) {
        Invoice existingInvoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn với ID: " + id));

        if (existingInvoice.getStatus() == Invoice.InvoiceStatus.PAID) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN, 
                    "Không được phép chỉnh sửa hoặc xóa hóa đơn đã thanh toán");
        }

        if (updatedInvoice.getElectricityOld() != null && updatedInvoice.getElectricityNew() != null) {
            if (updatedInvoice.getElectricityNew() < updatedInvoice.getElectricityOld()) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, 
                        "Chỉ số điện mới phải lớn hơn hoặc bằng chỉ số cũ!");
            }
        } else if (existingInvoice.getElectricityOld() != null && updatedInvoice.getElectricityNew() != null) {
            if (updatedInvoice.getElectricityNew() < existingInvoice.getElectricityOld()) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, 
                        "Chỉ số điện mới phải lớn hơn hoặc bằng chỉ số cũ!");
            }
        }

        if (updatedInvoice.getWaterOld() != null && updatedInvoice.getWaterNew() != null) {
            if (updatedInvoice.getWaterNew() < updatedInvoice.getWaterOld()) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, 
                        "Chỉ số nước mới phải lớn hơn hoặc bằng chỉ số cũ!");
            }
        } else if (existingInvoice.getWaterOld() != null && updatedInvoice.getWaterNew() != null) {
            if (updatedInvoice.getWaterNew() < existingInvoice.getWaterOld()) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, 
                        "Chỉ số nước mới phải lớn hơn hoặc bằng chỉ số cũ!");
            }
        }

        if (updatedInvoice.getElectricityOld() != null) existingInvoice.setElectricityOld(updatedInvoice.getElectricityOld());
        if (updatedInvoice.getElectricityNew() != null) existingInvoice.setElectricityNew(updatedInvoice.getElectricityNew());
        if (updatedInvoice.getWaterOld() != null) existingInvoice.setWaterOld(updatedInvoice.getWaterOld());
        if (updatedInvoice.getWaterNew() != null) existingInvoice.setWaterNew(updatedInvoice.getWaterNew());
        
        if (updatedInvoice.getElectricityPrice() != null) existingInvoice.setElectricityPrice(updatedInvoice.getElectricityPrice());
        if (updatedInvoice.getWaterPrice() != null) existingInvoice.setWaterPrice(updatedInvoice.getWaterPrice());
        if (updatedInvoice.getServiceFee() != null) existingInvoice.setServiceFee(updatedInvoice.getServiceFee());
        
        existingInvoice.calculateAmount();

        return invoiceRepository.save(existingInvoice);
    }

    /**
     * Xóa mềm hóa đơn
     */
    @Transactional
    public void deleteInvoice(Long id) {
        Invoice existingInvoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn với ID: " + id));

        if (existingInvoice.getStatus() == Invoice.InvoiceStatus.PAID) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN, 
                    "Không được phép chỉnh sửa hoặc xóa hóa đơn đã thanh toán");
        }

        existingInvoice.setDeleted(true);
        invoiceRepository.save(existingInvoice);
    }
}
