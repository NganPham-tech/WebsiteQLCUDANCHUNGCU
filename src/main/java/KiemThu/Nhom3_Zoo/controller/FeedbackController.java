package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.entity.Feedback;
import KiemThu.Nhom3_Zoo.entity.FeedbackReply;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.service.FeedbackService;
import KiemThu.Nhom3_Zoo.service.ResidentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final ResidentService residentService;

    // --- Resident Endpoints (premium template) ---
    @GetMapping("/resident/feedbacks/create")
    public String showCreateFeedbackForm(Model model, Principal principal) {
        if (principal == null) return "redirect:/auth/login";
        model.addAttribute("feedback", new Feedback());
        return "resident/feedback/create";
    }

    @PostMapping("/resident/feedbacks/create")
    public String createFeedback(@ModelAttribute Feedback feedback, Principal principal) {
        if (principal == null) return "redirect:/auth/login";
        
        Resident resident = residentService.findByPhone(principal.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cư dân"));
        
        feedbackService.submitFeedback(resident, feedback.getTitle(), feedback.getCategory(), feedback.getContent());
        return "redirect:/resident/feedbacks?success";
    }

    // Resident reply to admin
    @PostMapping("/resident/feedbacks/reply")
    public String residentReply(@RequestParam Long feedbackId, @RequestParam String message, Principal principal) {
        if (principal == null) return "redirect:/auth/login";
        
        Resident resident = residentService.findByPhone(principal.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cư dân"));

        feedbackService.addReply(feedbackId, message, FeedbackReply.SenderRole.RESIDENT, resident.getFullName());
        return "redirect:/resident/feedbacks?replied";
    }

    // --- Admin Endpoints ---
    @GetMapping("/admin/feedbacks")
    public String adminFeedbacks(Model model) {
        feedbackService.markAllResidentRepliesAsReadByAdmin();
        List<Feedback> feedbacks = feedbackService.getAllFeedbacks();
        model.addAttribute("feedbacks", feedbacks);
        return "admin/feedback/list";
    }

    @PostMapping("/admin/feedbacks/update-status")
    public String updateFeedbackStatus(@RequestParam Long id, 
                                        @RequestParam Feedback.FeedbackStatus status,
                                        @RequestParam(required = false) String adminNote,
                                        org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            feedbackService.updateFeedbackStatus(id, status, adminNote);
            return "redirect:/admin/feedbacks?success=Cập+nhật+trạng+thái+thành+công";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/feedbacks?openModal=" + id;
        }
    }

    // Admin reply to resident
    @PostMapping("/admin/feedbacks/reply")
    public String adminReply(@RequestParam Long feedbackId, @RequestParam String message) {
        feedbackService.addReply(feedbackId, message, FeedbackReply.SenderRole.ADMIN, "Ban Quản Lý");
        return "redirect:/admin/feedbacks?replied";
    }
}
