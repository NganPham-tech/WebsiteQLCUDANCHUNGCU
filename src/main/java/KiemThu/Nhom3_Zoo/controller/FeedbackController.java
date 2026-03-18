package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.entity.Feedback;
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

    // --- Resident Endpoints ---
    @GetMapping("/resident/feedbacks")
    public String residentFeedbacks(Model model, Principal principal) {
        if (principal == null) return "redirect:/auth/login";
        
        Resident resident = residentService.findByPhone(principal.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cư dân"));
                
        List<Feedback> feedbacks = feedbackService.getFeedbacksByResident(resident);
        model.addAttribute("feedbacks", feedbacks);
        return "resident/feedback/list";
    }

    @GetMapping("/resident/feedbacks/create")
    public String showCreateFeedbackForm(Model model, Principal principal) {
        if (principal == null) return "redirect:/auth/login";
        
        model.addAttribute("feedback", new Feedback());
        model.addAttribute("categories", Feedback.FeedbackCategory.values());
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

    // --- Admin Endpoints ---
    @GetMapping("/admin/feedbacks")
    public String adminFeedbacks(Model model) {
        List<Feedback> feedbacks = feedbackService.getAllFeedbacks();
        model.addAttribute("feedbacks", feedbacks);
        return "admin/feedback/list";
    }

    @PostMapping("/admin/feedbacks/update-status")
    public String updateFeedbackStatus(@RequestParam Long id, @RequestParam Feedback.FeedbackStatus status) {
        feedbackService.updateFeedbackStatus(id, status);
        return "redirect:/admin/feedbacks?success";
    }
}
