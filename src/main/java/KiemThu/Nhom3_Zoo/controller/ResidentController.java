package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.entity.*;
import KiemThu.Nhom3_Zoo.service.ResidentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/resident")
@RequiredArgsConstructor
public class ResidentController {

    private final ResidentService residentService;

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
            Principal principal,
            RedirectAttributes redirectAttributes) {
        Resident resident = residentService.findByPhone(principal.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin cư dân!"));
        try {
            residentService.changePassword(resident, oldPassword, newPassword);
            redirectAttributes.addFlashAttribute("success", "Đổi mật khẩu thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/resident/profile";
    }
}
