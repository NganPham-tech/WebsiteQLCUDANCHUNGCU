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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final ResidentService residentService;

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
                                        RedirectAttributes redirectAttributes) {
        try {
            feedbackService.updateFeedbackStatus(id, status, adminNote);
            redirectAttributes.addFlashAttribute("success", "Cập nhật trạng thái thành công!");
            return "redirect:/admin/feedbacks";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/feedbacks?openModal=" + id;
        }
    }

    @PostMapping("/admin/feedbacks/reply")
    public String adminReply(@RequestParam Long feedbackId, @RequestParam String message) {
        feedbackService.addReply(feedbackId, message, FeedbackReply.SenderRole.ADMIN, "Ban Quản Lý");
        return "redirect:/admin/feedbacks?openModal=" + feedbackId;
    }
}

