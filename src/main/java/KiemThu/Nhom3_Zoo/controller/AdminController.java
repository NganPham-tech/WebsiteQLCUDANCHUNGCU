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

    @ModelAttribute
    public void addAttributes(Model model) {
        model.addAttribute("pendingRequestsCount", adminService.countPendingRegistrations());
        // Có thể lấy tên admin từ SecurityContext nếu cần, tạm thời để mặc định
        model.addAttribute("adminName", "Quản trị viên");
    }

    
    @GetMapping("/dashboard")
    public String dashboard() {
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

    @PostMapping("/feedbacks/chat/{id}")
    public String sendChatMessage(@PathVariable Long id, 
                                  @RequestParam("content") String content, 
                                  java.security.Principal principal,
                                  RedirectAttributes redirectAttributes) {
        try {
            adminService.saveFeedbackMessage(id, content, principal.getName());
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/feedbacks";
    }
}
