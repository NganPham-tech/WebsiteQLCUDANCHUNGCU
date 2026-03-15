package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.entity.*;
import KiemThu.Nhom3_Zoo.service.ResidentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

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
}
