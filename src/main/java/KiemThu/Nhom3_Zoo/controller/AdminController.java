package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.entity.*;
import KiemThu.Nhom3_Zoo.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalResidents", adminService.countTotalResidents());
        model.addAttribute("emptyApartments", adminService.countEmptyApartments());
        model.addAttribute("pendingRequests", adminService.countPendingRegistrations());
        
        // Count unpaid invoices
        long unpaidCount = 0;
        try {
            unpaidCount = adminService.countUnpaidInvoices();
        } catch (Exception e) {
            // Fallback or handle appropriately
        }
        model.addAttribute("pendingInvoices", unpaidCount);
        
        // Pass JSON strings for charts
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            model.addAttribute("apartmentStatusStats", mapper.writeValueAsString(adminService.getApartmentStatusStats()));
            model.addAttribute("residentStatsByBuilding", mapper.writeValueAsString(adminService.getResidentStatsByBuilding()));
        } catch(Exception e) {
            model.addAttribute("apartmentStatusStats", "{}");
            model.addAttribute("residentStatsByBuilding", "{}");
        }
        
        return "admin/dashboard";
    }

    /**
     * Hiển thị danh sách yêu cầu đăng ký đang chờ duyệt
     */
    @GetMapping("/registrations")
    public String showRegistrations(Model model) {
        List<RegistrationRequest> pendingRequests = adminService.getPendingRegistrations();
        model.addAttribute("requests", pendingRequests);
        return "admin/registrations";
    }

    /**
     * Phê duyệt yêu cầu đăng ký
     */
    @PostMapping("/registrations/approve/{id}")
    public String approveRegistration(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            adminService.approveRegistration(id);
            redirectAttributes.addFlashAttribute("success", "Đã phê duyệt và cấp tài khoản cho cư dân thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/registrations";
    }

    /**
     * Từ chối yêu cầu đăng ký
     */
    @PostMapping("/registrations/reject/{id}")
    public String rejectRegistration(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            adminService.rejectRegistration(id);
            redirectAttributes.addFlashAttribute("success", "Đã từ chối yêu cầu đăng ký.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/registrations";
    }

    // --- Module Phản ánh ---
    // GET /admin/feedbacks và POST /admin/feedbacks/update-status
    // đã chuyển sang FeedbackController.java

    // --- Module Thông báo ---
    // Đã chuyển sang AnnouncementController.java
}
