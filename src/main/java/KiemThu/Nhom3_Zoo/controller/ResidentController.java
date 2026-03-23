package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.entity.*;
import KiemThu.Nhom3_Zoo.service.ResidentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.io.InputStream;
import java.nio.file.*;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/resident")
public class ResidentController {

    private final ResidentService residentService;
    private final KiemThu.Nhom3_Zoo.service.FeedbackService feedbackService;

    public ResidentController(ResidentService residentService, KiemThu.Nhom3_Zoo.service.FeedbackService feedbackService) {
        this.residentService = residentService;
        this.feedbackService = feedbackService;
    }

    @GetMapping("/home")
    public String home(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/auth/login";
        }

        String phone = principal.getName();
        Resident resident = residentService.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin cư dân!"));

        model.addAttribute("resident", resident);
        model.addAttribute("apartment", resident.getApartment());
        
        // Lấy hóa đơn mới nhất chưa thanh toán
        model.addAttribute("latestInvoice", residentService.getLatestUnpaidInvoice(resident).orElse(null));
        
        // Lấy thông báo mới nhất
        model.addAttribute("latestAnnouncement", residentService.getLatestAnnouncement().orElse(null));
        
        // Lấy phản ánh mới nhất
        model.addAttribute("latestFeedback", residentService.getLatestFeedback(resident).orElse(null));

        return "resident/home";
    }

    @GetMapping("/announcements")
    public String residentAnnouncements(Model model, Principal principal) {
        if (principal == null) return "redirect:/auth/login";
        model.addAttribute("announcements", residentService.getAllAnnouncements());
        return "resident/announcement/list";
    }

    @GetMapping("/feedbacks")
    public String showFeedbacks(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/auth/login";
        }
        String phone = principal.getName();
        Resident resident = residentService.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Cư dân không tồn tại!"));
        
        // Cập nhật trạng thái đã đọc
        feedbackService.markAllAdminRepliesAsReadByResident(resident);
        
        model.addAttribute("feedbacks", residentService.getFeedbacksByResident(resident));
        model.addAttribute("resident", resident);
        model.addAttribute("newFeedback", new Feedback());
        return "resident/feedbacks";
    }

    @PostMapping("/feedbacks/send")
    public String sendFeedback(@ModelAttribute Feedback feedback, 
                               @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                               Principal principal, 
                               RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/auth/login";
        }
        try {
            String phone = principal.getName();
            Resident resident = residentService.findByPhone(phone)
                    .orElseThrow(() -> new RuntimeException("Cư dân không tồn tại!"));
            
            feedback.setResident(resident);
            
            // Xử lý ẩn danh
            if (feedback.getAnonymous() == null) {
                feedback.setAnonymous(false);
            }

            if (imageFile != null && !imageFile.isEmpty()) {
                String fileName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
                Path uploadPath = Paths.get("uploads/");
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                try (InputStream inputStream = imageFile.getInputStream()) {
                    Files.copy(inputStream, uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                }
                feedback.setImageUrl("/uploads/" + fileName);
            }
            
            residentService.saveFeedback(feedback);
            redirectAttributes.addFlashAttribute("success", "Gửi phản ánh thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/resident/feedbacks";
    }

    @PostMapping("/feedbacks/rate/{id}")
    public String rateFeedback(@PathVariable Long id, 
                               @RequestParam("rating") Integer rating,
                               @RequestParam("ratingComment") String ratingComment,
                               RedirectAttributes redirectAttributes) {
        try {
            Feedback feedback = residentService.getFeedbackById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy phản ánh!"));
            
            if (feedback.getStatus() != Feedback.FeedbackStatus.DONE) {
                throw new RuntimeException("Chỉ có thể đánh giá phản ánh đã hoàn thành!");
            }

            feedback.setRating(rating);
            feedback.setRatingComment(ratingComment);
            residentService.saveFeedback(feedback);
            redirectAttributes.addFlashAttribute("success", "Cảm ơn bạn đã đánh giá!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/resident/feedbacks";
    }

    @GetMapping("/profile")
    public String profile(Model model, Principal principal) {
        if (principal == null) return "redirect:/auth/login";
        Resident resident = residentService.findByPhone(principal.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin cư dân!"));
        model.addAttribute("resident", resident);
        model.addAttribute("apartment", resident.getApartment());
        return "resident/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(
            @RequestParam String phone,
            @RequestParam String email,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        Resident resident = residentService.findByPhone(principal.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin cư dân!"));
        try {
            residentService.updateProfile(resident, phone, email);
            if (!principal.getName().equals(phone)) {
                redirectAttributes.addFlashAttribute("success", "Đổi số điện thoại thành công. Vui lòng đăng nhập lại!");
                return "redirect:/auth/logout";
            }
            redirectAttributes.addFlashAttribute("success", "Cập nhật thông tin thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/resident/profile";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        Resident resident = residentService.findByPhone(principal.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin cư dân!"));
        try {
            // Ràng buộc khớp mật khẩu nhập lại
            if (!newPassword.equals(confirmPassword)) {
                throw new RuntimeException("Mật khẩu nhập lại không khớp!");
            }
            
            residentService.changePassword(resident, oldPassword, newPassword);
            redirectAttributes.addFlashAttribute("success", "Đổi mật khẩu thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/resident/profile";
    }
}
