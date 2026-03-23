package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.entity.Announcement;
import KiemThu.Nhom3_Zoo.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/admin/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public String adminAnnouncements(Model model) {
        List<Announcement> announcements = announcementService.getAllAnnouncements();
        model.addAttribute("announcements", announcements);
        return "admin/announcement/list";
    }

    @GetMapping("/create")
    public String showCreateAnnouncementForm(Model model) {
        model.addAttribute("announcement", new Announcement());
        return "admin/announcement/create";
    }

    @PostMapping("/create")
    public String createAnnouncement(@RequestParam String title, @RequestParam String content) {
        announcementService.createAnnouncement(title, content);
        return "redirect:/admin/announcements?success";
    }
}
