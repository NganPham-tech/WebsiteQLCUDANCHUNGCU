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
    
    @GetMapping("/feedbacks")
    public String showFeedbacks(Model model) {
        model.addAttribute("feedbacks", adminService.getAllFeedbacks());
        return "admin/feedbacks";
    }

    @PostMapping("/feedbacks/update-status/{id}")
    public String updateFeedbackStatus(@PathVariable Long id, @RequestParam Feedback.FeedbackStatus status, RedirectAttributes redirectAttributes) {
        try {
            adminService.updateFeedbackStatus(id, status);
            redirectAttributes.addFlashAttribute("success", "Cập nhật trạng thái phản ánh thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/feedbacks";
    }

    // --- Module Thông báo ---

    @GetMapping("/announcements")
    public String showAnnouncements(Model model) {
        model.addAttribute("announcements", adminService.getAllAnnouncements());
        model.addAttribute("newAnnouncement", new Announcement());
        return "admin/announcements";
    }

    @PostMapping("/announcements/add")
    public String addAnnouncement(@ModelAttribute Announcement announcement, RedirectAttributes redirectAttributes) {
        try {
            adminService.saveAnnouncement(announcement);
            redirectAttributes.addFlashAttribute("success", "Đăng thông báo thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/announcements";
    }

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


