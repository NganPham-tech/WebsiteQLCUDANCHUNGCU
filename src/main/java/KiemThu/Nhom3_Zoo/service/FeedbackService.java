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
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final FeedbackReplyRepository feedbackReplyRepository;
    private final ResidentRepository residentRepository;

    public FeedbackService(FeedbackRepository feedbackRepository,
                           FeedbackReplyRepository feedbackReplyRepository,
                           ResidentRepository residentRepository) {
        this.feedbackRepository = feedbackRepository;
        this.feedbackReplyRepository = feedbackReplyRepository;
        this.residentRepository = residentRepository;
    }

    public void markAllResidentRepliesAsReadByAdmin() {
        feedbackReplyRepository.markAllAsReadByRole(FeedbackReply.SenderRole.RESIDENT);
    }
    
    public void markAllAdminRepliesAsReadByResident(Resident resident) {
        feedbackReplyRepository.markAllAsReadForResident(resident, FeedbackReply.SenderRole.ADMIN);
    }

    public Feedback submitFeedback(Resident resident, String title, String category, String content) {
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
