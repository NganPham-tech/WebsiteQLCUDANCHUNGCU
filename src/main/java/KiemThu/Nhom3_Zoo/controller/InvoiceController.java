package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.dto.InvoiceDTO;
import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.entity.Invoice;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.repository.ApartmentRepository;
import KiemThu.Nhom3_Zoo.service.InvoicePdfService;
import KiemThu.Nhom3_Zoo.service.InvoiceService;
import KiemThu.Nhom3_Zoo.service.ResidentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final ResidentService residentService;
    private final ApartmentRepository apartmentRepository;
    private final KiemThu.Nhom3_Zoo.service.ConfigService configService;
    private final KiemThu.Nhom3_Zoo.service.AuditLogService auditLogService;
    private final InvoicePdfService invoicePdfService;
    private final java.util.Map<String, Object> responseMap = new java.util.HashMap<>();

    public InvoiceController(InvoiceService invoiceService,
                             ResidentService residentService,
                             ApartmentRepository apartmentRepository,
                             KiemThu.Nhom3_Zoo.service.ConfigService configService,
                             KiemThu.Nhom3_Zoo.service.AuditLogService auditLogService,
                             InvoicePdfService invoicePdfService) {
        this.invoiceService = invoiceService;
        this.residentService = residentService;
        this.apartmentRepository = apartmentRepository;
        this.configService = configService;
        this.auditLogService = auditLogService;
        this.invoicePdfService = invoicePdfService;
    }

    // ======================== ADMIN ========================

    /**
     * Danh sách hóa đơn toàn tòa nhà (có lọc theo trạng thái)
     */
    @GetMapping("/admin/invoices")
    public String adminInvoiceList(@RequestParam(required = false) String status, Model model) {
        List<Invoice> invoices;

        if (status != null && !status.isEmpty() && !status.equals("ALL")) {
            try {
                Invoice.InvoiceStatus invoiceStatus = Invoice.InvoiceStatus.valueOf(status);
                invoices = invoiceService.getInvoicesByStatus(invoiceStatus);
            } catch (IllegalArgumentException e) {
                invoices = invoiceService.getAllInvoices();
            }
        } else {
            invoices = invoiceService.getAllInvoices();
        }

        model.addAttribute("invoices", invoices);
        model.addAttribute("currentStatus", status != null ? status : "ALL");
        return "admin/invoice/list";
    }

    /**
     * Form tạo hóa đơn mới
     */
    @GetMapping("/admin/invoices/create")
    public String showCreateInvoiceForm(Model model) {
        List<Apartment> apartments = apartmentRepository.findAll().stream()
                .filter(a -> "OCCUPIED".equals(a.getStatus()))
                .toList();
        model.addAttribute("apartments", apartments);

        // Giá mặc định từ cấu hình hệ thống
        model.addAttribute("defaultElectricityPrice", configService.getElectricityPrice());
        model.addAttribute("defaultWaterPrice", configService.getWaterPrice());
        model.addAttribute("defaultServiceFee", configService.getServiceFeePrice());

        // Tháng/năm hiện tại
        LocalDate now = LocalDate.now();
        model.addAttribute("currentMonth", now.getMonthValue());
        model.addAttribute("currentYear", now.getYear());

        return "admin/invoice/create";
    }

    /**
     * Submit tạo hóa đơn
     */
    @PostMapping("/admin/invoices/create")
    public String createInvoice(
            @RequestParam Long apartmentId,
            @RequestParam Integer billingMonth,
            @RequestParam Integer billingYear,
            @RequestParam Integer electricityOld,
            @RequestParam Integer electricityNew,
            @RequestParam BigDecimal electricityPrice,
            @RequestParam Integer waterOld,
            @RequestParam Integer waterNew,
            @RequestParam BigDecimal waterPrice,
            @RequestParam BigDecimal serviceFee,
            RedirectAttributes redirectAttributes) {

        try {
            Apartment apartment = apartmentRepository.findById(apartmentId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy căn hộ!"));

            Invoice invoice = new Invoice();
            invoice.setApartment(apartment);
            invoice.setBillingMonth(billingMonth);
            invoice.setBillingYear(billingYear);
            invoice.setElectricityOld(electricityOld);
            invoice.setElectricityNew(electricityNew);
            invoice.setElectricityPrice(electricityPrice);
            invoice.setWaterOld(waterOld);
            invoice.setWaterNew(waterNew);
            invoice.setWaterPrice(waterPrice);
            invoice.setServiceFee(serviceFee);
            invoice.setType(Invoice.InvoiceType.SERVICE); // Mặc định cho hóa đơn tổng hợp

            invoiceService.createInvoice(invoice);
            redirectAttributes.addFlashAttribute("success", "Tạo hóa đơn thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/invoices/create";
        }

        return "redirect:/admin/invoices";
    }

    /**
     * Xác nhận đã thu tiền
     */
    @PostMapping("/admin/invoices/mark-paid/{id}")
    public String markAsPaid(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            invoiceService.markAsPaid(id);
            redirectAttributes.addFlashAttribute("success", "Đã xác nhận thu tiền thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/invoices";
    }

    /**
     * API lấy chỉ số cũ (điện, nước) của căn hộ
     */
    @GetMapping("/admin/invoices/latest-indices/{apartmentId}")
    @ResponseBody
    public java.util.Map<String, Integer> getLatestIndices(@PathVariable Long apartmentId) {
        return invoiceService.getLatestIndicesByApartment(apartmentId);
    }

    // ======================== RESIDENT ========================

    /**
     * Danh sách hóa đơn cá nhân
     */
    @GetMapping("/resident/invoices")
    public String residentInvoiceList(Model model, Principal principal) {
        if (principal == null) return "redirect:/auth/login";

        Resident resident = residentService.findByPhone(principal.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cư dân"));

        List<Invoice> invoices = invoiceService.getInvoicesByResident(resident);
        model.addAttribute("invoices", invoices);
        model.addAttribute("resident", resident);
        return "resident/invoice/list";
    }

    /**
     * Chi tiết hóa đơn
     */
    @GetMapping("/resident/invoices/{id}")
    public String residentInvoiceDetail(@PathVariable Long id, Model model, Principal principal) {
        if (principal == null) return "redirect:/auth/login";

        Resident resident = residentService.findByPhone(principal.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cư dân"));

        Invoice invoice = invoiceService.getInvoiceById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn!"));

        // Kiểm tra quyền truy cập
        if (!invoice.getResident().getId().equals(resident.getId())) {
            return "redirect:/resident/invoices";
        }

        model.addAttribute("invoice", invoice);
        model.addAttribute("resident", resident);
        return "resident/invoice/detail";
    }

    /**
     * Giả lập thanh toán
     */
    @PostMapping("/resident/invoices/pay/{id}")
    public String payInvoice(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/auth/login";

        try {
            Resident resident = residentService.findByPhone(principal.getName())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy cư dân"));

            invoiceService.payInvoice(id, resident);
            redirectAttributes.addFlashAttribute("success", "Thanh toán hóa đơn thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/resident/invoices/" + id;
    }

    // ======================== API Backend cho Update và Soft Delete ========================
    @PutMapping("/admin/api/invoices/{id}")
    @ResponseBody
    public org.springframework.http.ResponseEntity<?> updateInvoice(@PathVariable Long id, @RequestBody Invoice updatedInvoice, 
                                                                    java.security.Principal principal, 
                                                                    jakarta.servlet.http.HttpServletRequest request) {
        String adminName = principal != null ? principal.getName() : "Admin";
        String ipAddress = request != null ? request.getRemoteAddr() : "Unknown";
        try {
            Invoice result = invoiceService.updateInvoice(id, updatedInvoice);
            auditLogService.logAdminAction(adminName, "SỬA_HÓA_ĐƠN", "API cập nhật hóa đơn ID " + id, "INFO", ipAddress);
            return org.springframework.http.ResponseEntity.ok(result);
        } catch (org.springframework.web.server.ResponseStatusException ex) {
            auditLogService.logAdminAction(adminName, "SỬA_HÓA_ĐƠN_BỊ_CHẶN", "Cảnh báo: Admin thử can thiệp dữ liệu tài chính đã chốt (Hóa đơn ID " + id + ")", "CRITICAL", ipAddress);
            return org.springframework.http.ResponseEntity.status(ex.getStatusCode()).body(ex.getReason());
        } catch (Exception ex) {
            return org.springframework.http.ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @DeleteMapping("/admin/api/invoices/{id}")
    @ResponseBody
    public org.springframework.http.ResponseEntity<?> deleteInvoice(@PathVariable Long id, 
                                                                    java.security.Principal principal, 
                                                                    jakarta.servlet.http.HttpServletRequest request) {
        String adminName = principal != null ? principal.getName() : "Admin";
        String ipAddress = request != null ? request.getRemoteAddr() : "Unknown";
        try {
            invoiceService.deleteInvoice(id);
            auditLogService.logAdminAction(adminName, "XÓA_HÓA_ĐƠN", "API xóa mềm hóa đơn ID " + id, "WARNING", ipAddress);
            return org.springframework.http.ResponseEntity.ok().body(java.util.Map.of("message", "Xóa hóa đơn thành công!"));
        } catch (org.springframework.web.server.ResponseStatusException ex) {
            auditLogService.logAdminAction(adminName, "XÓA_HÓA_ĐƠN_BỊ_CHẶN", "Cảnh báo: Admin thử can thiệp dữ liệu tài chính đã chốt (Hóa đơn ID " + id + ")", "CRITICAL", ipAddress);
            return org.springframework.http.ResponseEntity.status(ex.getStatusCode()).body(ex.getReason());
        } catch (Exception ex) {
            return org.springframework.http.ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    // ======================== ENDPOINTS cho Form Giao Diện ========================
    @GetMapping("/admin/invoices/edit/{id}")
    public String showEditInvoiceForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Invoice invoice = invoiceService.getInvoiceById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn!"));
            if (invoice.getStatus() == Invoice.InvoiceStatus.PAID) {
                redirectAttributes.addFlashAttribute("error", "Không được phép chỉnh sửa hóa đơn đã thanh toán!");
                return "redirect:/admin/invoices";
            }
            model.addAttribute("invoice", invoice);
            return "admin/invoice/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/invoices";
        }
    }

    @PostMapping("/admin/invoices/edit/{id}")
    public String updateInvoiceForm(@PathVariable Long id, @ModelAttribute Invoice updatedInvoice, 
                                    java.security.Principal principal, 
                                    jakarta.servlet.http.HttpServletRequest request,
                                    RedirectAttributes redirectAttributes) {
        String adminName = principal != null ? principal.getName() : "Admin";
        String ipAddress = request != null ? request.getRemoteAddr() : "Unknown";
        try {
            invoiceService.updateInvoice(id, updatedInvoice);
            auditLogService.logAdminAction(adminName, "SỬA_HÓA_ĐƠN", "Form cập nhật hóa đơn ID " + id, "INFO", ipAddress);
            redirectAttributes.addFlashAttribute("success", "Cập nhật hóa đơn thành công!");
        } catch (org.springframework.web.server.ResponseStatusException ex) {
            auditLogService.logAdminAction(adminName, "SỬA_HÓA_ĐƠN_BỊ_CHẶN", "Cảnh báo: Admin thử can thiệp dữ liệu tài chính đã chốt (Hóa đơn ID " + id + ")", "CRITICAL", ipAddress);
            redirectAttributes.addFlashAttribute("error", ex.getReason());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/invoices";
    }

    @PostMapping("/admin/invoices/delete/{id}")
    public String deleteInvoiceForm(@PathVariable Long id, 
                                    java.security.Principal principal, 
                                    jakarta.servlet.http.HttpServletRequest request,
                                    RedirectAttributes redirectAttributes) {
        String adminName = principal != null ? principal.getName() : "Admin";
        String ipAddress = request != null ? request.getRemoteAddr() : "Unknown";
        try {
            invoiceService.deleteInvoice(id);
            auditLogService.logAdminAction(adminName, "XÓA_HÓA_ĐƠN", "Form xóa mềm hóa đơn ID " + id, "WARNING", ipAddress);
            redirectAttributes.addFlashAttribute("success", "Xóa hóa đơn thành công!");
        } catch (org.springframework.web.server.ResponseStatusException ex) {
            auditLogService.logAdminAction(adminName, "XÓA_HÓA_ĐƠN_BỊ_CHẶN", "Cảnh báo: Admin thử can thiệp dữ liệu tài chính đã chốt (Hóa đơn ID " + id + ")", "CRITICAL", ipAddress);
            redirectAttributes.addFlashAttribute("error", ex.getReason());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/invoices";
    }

    // ======================== PDF EXPORT ========================

    /**
     * Admin: tải xuống PDF hóa đơn theo ID.
     * URL: GET /admin/invoices/{id}/pdf
     */
    @GetMapping("/admin/invoices/{id}/pdf")
    @ResponseBody
    public ResponseEntity<byte[]> adminDownloadInvoicePdf(@PathVariable Long id, Principal principal) {
        Invoice invoice = invoiceService.getInvoiceById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn!"));

        InvoiceDTO dto = buildInvoiceDTO(invoice);
        ByteArrayInputStream pdfStream = invoicePdfService.exportInvoicePdf(dto);

        String filename = "hoa-don-" + invoice.getApartment().getRoomNumber()
                + "-" + invoice.getBillingMonth() + "-" + invoice.getBillingYear() + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfStream.readAllBytes());
    }

    /**
     * Resident: tải xuống PDF hóa đơn của chính mình.
     * URL: GET /resident/invoices/{id}/pdf
     */
    @GetMapping("/resident/invoices/{id}/pdf")
    @ResponseBody
    public ResponseEntity<byte[]> residentDownloadInvoicePdf(@PathVariable Long id, Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).build();
        }

        Resident resident = residentService.findByPhone(principal.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cư dân"));

        Invoice invoice = invoiceService.getInvoiceById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn!"));

        // Kiểm tra quyền: chỉ tải hóa đơn của mình
        if (!invoice.getResident().getId().equals(resident.getId())) {
            return ResponseEntity.status(403).build();
        }

        InvoiceDTO dto = buildInvoiceDTO(invoice);
        ByteArrayInputStream pdfStream = invoicePdfService.exportInvoicePdf(dto);

        String filename = "hoa-don-" + invoice.getApartment().getRoomNumber()
                + "-" + invoice.getBillingMonth() + "-" + invoice.getBillingYear() + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfStream.readAllBytes());
    }

    // ──────────────────── Private helpers ────────────────────

    /**
     * Chuyển Invoice entity → InvoiceDTO để truyền sang PDF service.
     */
    private InvoiceDTO buildInvoiceDTO(Invoice invoice) {
        String residentName = (invoice.getResident() != null)
                ? invoice.getResident().getFullName()
                : "—";
        String apartmentCode = (invoice.getApartment() != null)
                ? invoice.getApartment().getRoomNumber()
                : "—";
        String monthYear = "Tháng " + invoice.getBillingMonth() + "/" + invoice.getBillingYear();

        return InvoiceDTO.builder()
                .residentName(residentName)
                .apartmentCode(apartmentCode)
                .monthYear(monthYear)
                .electricityOld(invoice.getElectricityOld())
                .electricityNew(invoice.getElectricityNew())
                .electricityPrice(invoice.getElectricityPrice())
                .waterOld(invoice.getWaterOld())
                .waterNew(invoice.getWaterNew())
                .waterPrice(invoice.getWaterPrice())
                .serviceFee(invoice.getServiceFee())
                .totalAmount(invoice.getAmount())
                .build();
    }
}
