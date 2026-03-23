package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.entity.*;
import KiemThu.Nhom3_Zoo.service.AdminService;
import KiemThu.Nhom3_Zoo.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final AdminUserService adminUserService;

    @GetMapping("/dashboard")
    public String dashboard() {
        return "admin/dashboard";
    }

    /**
     * Trang quản lý tài khoản & phân quyền (Thymeleaf).
     */
    @GetMapping("/users")
    public String userManagement(
            Model model,
            Principal principal,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {
        if (principal == null) {
            return "redirect:/auth/login";
        }
        model.addAttribute("users", adminUserService.listUsersFiltered(q, role, status));
        model.addAttribute("currentAdminUserId", adminUserService.getUserIdByUsername(principal.getName()));
        model.addAttribute("searchQ", q != null ? q : "");
        model.addAttribute("filterRole", role != null && !role.isBlank() ? role : "ALL");
        model.addAttribute("filterStatus", status != null && !status.isBlank() ? status : "ALL");
        return "admin/users";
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
    public String approveRegistration(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            if (principal == null) {
                return "redirect:/auth/login";
            }
            adminService.approveRegistration(id, principal.getName());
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
    public String rejectRegistration(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            if (principal == null) {
                return "redirect:/auth/login";
            }
            adminService.rejectRegistration(id, principal.getName());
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
