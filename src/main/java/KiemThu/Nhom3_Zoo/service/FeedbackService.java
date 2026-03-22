package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.Feedback;
import KiemThu.Nhom3_Zoo.entity.FeedbackReply;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.repository.FeedbackRepository;
import KiemThu.Nhom3_Zoo.repository.FeedbackReplyRepository;
import KiemThu.Nhom3_Zoo.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final FeedbackReplyRepository feedbackReplyRepository;
    private final ResidentRepository residentRepository;

    public void markAllResidentRepliesAsReadByAdmin() {
        feedbackReplyRepository.markAllAsReadByRole(FeedbackReply.SenderRole.RESIDENT);
    }
    
    public void markAllAdminRepliesAsReadByResident(Resident resident) {
        feedbackReplyRepository.markAllAsReadForResident(resident, FeedbackReply.SenderRole.ADMIN);
    }

    public Feedback submitFeedback(Resident resident, String title, String category, String content) {
        if (title == null || title.trim().length() < 5) {
            throw new IllegalArgumentException("Tiêu đề phản ánh phải có ít nhất 5 ký tự.");
        }
        Feedback feedback = new Feedback();
        feedback.setResident(resident);
        feedback.setTitle(title);
        feedback.setCategory(category);
        feedback.setContent(content);
        feedback.setStatus(Feedback.FeedbackStatus.PENDING);
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getFeedbacksByResident(Resident resident) {
        return feedbackRepository.findAllByResidentOrderByCreatedAtDesc(resident);
    }

    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAllByOrderByCreatedAtDesc();
    }

    public Feedback getFeedbackById(Long id) {
        return feedbackRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid feedback Id:" + id));
    }

    public void updateFeedbackStatus(Long id, Feedback.FeedbackStatus status, String adminNote) {
        Feedback feedback = getFeedbackById(id);
        
        // Luồng trạng thái: PENDING -> PROCESSING -> DONE
        // Trạng thái chỉ được đi theo chiều tiến.
        if (status.ordinal() <= feedback.getStatus().ordinal()) {
            throw new IllegalStateException("Trạng thái chỉ được chuyển theo chiều tiến (PENDING -> PROCESSING -> DONE).");
        }
        
        // Không được phép chuyển ngược từ DONE về PENDING (Đã bao hàm ở trên nhưng check kỹ)
        if (feedback.getStatus() == Feedback.FeedbackStatus.DONE) {
            throw new IllegalStateException("Không thể thay đổi trạng thái của phản ánh đã hoàn thành.");
        }

        feedback.setStatus(status);
        feedback.setAdminNote(adminNote);
        feedback.setUpdatedAt(java.time.LocalDateTime.now());
        feedbackRepository.save(feedback);
    }

    public FeedbackReply addReply(Long feedbackId, String message, FeedbackReply.SenderRole senderRole, String senderName) {
        Feedback feedback = getFeedbackById(feedbackId);
        FeedbackReply reply = new FeedbackReply();
        reply.setFeedback(feedback);
        reply.setMessage(message);
        reply.setSenderRole(senderRole);
        reply.setSenderName(senderName);
        return feedbackReplyRepository.save(reply);
    }

    public List<FeedbackReply> getReplies(Long feedbackId) {
        Feedback feedback = getFeedbackById(feedbackId);
        return feedbackReplyRepository.findAllByFeedbackOrderByCreatedAtAsc(feedback);
    }
}
