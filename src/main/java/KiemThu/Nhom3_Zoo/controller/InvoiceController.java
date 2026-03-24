package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.entity.Invoice;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.repository.ApartmentRepository;
import KiemThu.Nhom3_Zoo.service.AuditLogService;
import KiemThu.Nhom3_Zoo.service.InvoiceService;
import KiemThu.Nhom3_Zoo.service.ResidentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final ResidentService residentService;
    private final ApartmentRepository apartmentRepository;
    private final AuditLogService auditLogService;
    private final java.util.Map<String, Object> responseMap = new java.util.HashMap<>();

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

        // Giá mặc định
        model.addAttribute("defaultElectricityPrice", new BigDecimal("3500"));
        model.addAttribute("defaultWaterPrice", new BigDecimal("15000"));
        model.addAttribute("defaultServiceFee", new BigDecimal("500000"));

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
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/auth/login";
        }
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
            invoice.setType(Invoice.InvoiceType.SERVICE);

            Invoice saved = invoiceService.createInvoice(invoice);
            auditLogService.saveLog(principal.getName(), "INVOICE_CREATE",
                    "Hóa đơn #" + saved.getId() + " — căn " + apartment.getRoomNumber()
                            + " — kỳ " + billingMonth + "/" + billingYear);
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
    public String markAsPaid(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/auth/login";
        }
        try {
            invoiceService.markAsPaid(id);
            invoiceService.getInvoiceById(id).ifPresent(inv ->
                    auditLogService.saveLog(principal.getName(), "INVOICE_MARK_PAID",
                            "Hóa đơn #" + inv.getId() + " — căn " + inv.getApartment().getRoomNumber()
                                    + " — kỳ " + inv.getBillingMonth() + "/" + inv.getBillingYear()));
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
}
