package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.entity.Feedback;
import KiemThu.Nhom3_Zoo.entity.FeedbackReply;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.repository.FeedbackRepository;
import KiemThu.Nhom3_Zoo.repository.FeedbackReplyRepository;
import KiemThu.Nhom3_Zoo.service.AdminService;
import KiemThu.Nhom3_Zoo.service.ResidentService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import org.springframework.ui.Model;

@ControllerAdvice
public class GlobalControllerAdvice {
    
    private final AdminService adminService;
    private final ResidentService residentService;
    private final FeedbackRepository feedbackRepo;
    private final FeedbackReplyRepository replyRepo;

    public GlobalControllerAdvice(AdminService adminService,
                                 ResidentService residentService,
                                 FeedbackRepository feedbackRepo,
                                 FeedbackReplyRepository replyRepo) {
        this.adminService = adminService;
        this.residentService = residentService;
        this.feedbackRepo = feedbackRepo;
        this.replyRepo = replyRepo;
    }

    @ModelAttribute
    public void addGlobalAttributes(HttpServletRequest request, Principal principal, Model model) {
        String uri = request.getRequestURI();
        
        if (uri.startsWith("/admin")) {
            model.addAttribute("pendingRequestsCount", adminService.countPendingRegistrations());
            model.addAttribute("adminName", "Quản trị viên");
            
            long pendingFeedbacks = feedbackRepo.countByStatus(Feedback.FeedbackStatus.PENDING);
            long unreadAdminReplies = replyRepo.countByIsReadFalseAndSenderRole(FeedbackReply.SenderRole.RESIDENT);
            model.addAttribute("unreadAdminFeedbackCount", pendingFeedbacks + unreadAdminReplies);
            
            // Build notification dropdown for Admin
            java.util.List<KiemThu.Nhom3_Zoo.dto.NotificationDTO> adminNotifications = new java.util.ArrayList<>();
            
            // 1. Pending Feedbacks
            java.util.List<Feedback> pendingItems = feedbackRepo.findByStatusOrderByCreatedAtDesc(Feedback.FeedbackStatus.PENDING);
            for (Feedback f : pendingItems) {
                adminNotifications.add(new KiemThu.Nhom3_Zoo.dto.NotificationDTO(
                    "Phản ánh mới cần duyệt: " + f.getTitle(),
                    "/admin/feedbacks?openModal=" + f.getId(),
                    f.getCreatedAt(),
                    true
                ));
            }
            
            // 2. Unread replies
            java.util.List<FeedbackReply> unreadReplies = replyRepo.findByIsReadFalseAndSenderRoleOrderByCreatedAtDesc(FeedbackReply.SenderRole.RESIDENT);
            for (FeedbackReply r : unreadReplies) {
                adminNotifications.add(new KiemThu.Nhom3_Zoo.dto.NotificationDTO(
                    "Cư dân kề: " + r.getSenderName() + " vừa nhắn tin.",
                    "/admin/feedbacks?openModal=" + r.getFeedback().getId(),
                    r.getCreatedAt(),
                    true
                ));
            }
            
            // Sort combined
            adminNotifications.sort((a,b) -> b.getTime().compareTo(a.getTime()));
            // Take top 5
            if (adminNotifications.size() > 5) {
                adminNotifications = adminNotifications.subList(0, 5);
            }
            model.addAttribute("adminNotifications", adminNotifications);
            
        } else if (uri.startsWith("/resident")) {
            if (principal != null) {
                residentService.findByPhone(principal.getName()).ifPresent(resident -> {
                    long unreadResidentReplies = replyRepo.countUnreadForResident(resident, FeedbackReply.SenderRole.ADMIN);
                    model.addAttribute("unreadResidentFeedbackCount", unreadResidentReplies);
                    
                    // Build notification dropdown for Resident
                    java.util.List<KiemThu.Nhom3_Zoo.dto.NotificationDTO> residentNotifications = new java.util.ArrayList<>();
                    
                    java.util.List<FeedbackReply> unreadReps = replyRepo.findUnreadForResident(resident, FeedbackReply.SenderRole.ADMIN);
                    for (FeedbackReply r : unreadReps) {
                        residentNotifications.add(new KiemThu.Nhom3_Zoo.dto.NotificationDTO(
                            "BQL vừa trả lời: " + r.getFeedback().getTitle(),
                            "/resident/feedbacks?openModal=" + r.getFeedback().getId(),
                            r.getCreatedAt(),
                            true
                        ));
                    }
                    
                    residentNotifications.sort((a,b) -> b.getTime().compareTo(a.getTime()));
                    if (residentNotifications.size() > 5) {
                        residentNotifications = residentNotifications.subList(0, 5);
                    }
                    model.addAttribute("residentNotifications", residentNotifications);
                });
            }
        }
    }
}
