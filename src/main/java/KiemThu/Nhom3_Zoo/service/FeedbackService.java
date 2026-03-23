package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.Feedback;
import KiemThu.Nhom3_Zoo.entity.FeedbackReply;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.repository.FeedbackRepository;
import KiemThu.Nhom3_Zoo.repository.FeedbackReplyRepository;
import KiemThu.Nhom3_Zoo.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final FeedbackReplyRepository feedbackReplyRepository;
    private final ResidentRepository residentRepository;

    @Value("${upload.path}")
    private String uploadPath;

    public void markAllResidentRepliesAsReadByAdmin() {
        feedbackReplyRepository.markAllAsReadByRole(FeedbackReply.SenderRole.RESIDENT);
    }
    
    public void markAllAdminRepliesAsReadByResident(Resident resident) {
        feedbackReplyRepository.markAllAsReadForResident(resident, FeedbackReply.SenderRole.ADMIN);
    }

    public Feedback submitFeedback(Resident resident, String title, String category, String content, Boolean anonymous, MultipartFile file) throws IOException {
        if (title == null || title.trim().length() < 5) {
            throw new IllegalArgumentException("Tiêu đề phản ánh phải có ít nhất 5 ký tự.");
        }
        
        Feedback feedback = new Feedback();
        feedback.setResident(resident);
        feedback.setTitle(title);
        feedback.setCategory(category);
        feedback.setContent(content);
        feedback.setAnonymous(Objects.requireNonNullElse(anonymous, false));
        feedback.setStatus(Feedback.FeedbackStatus.PENDING);
        
        if (file != null && !file.isEmpty()) {
            feedback.setImageUrl(saveImage(file));
        }

        return feedbackRepository.save(feedback);
    }

    private String saveImage(MultipartFile file) throws IOException {
        // Kiểm tra dung lượng (Double check dù đã cấu hình ở properties)
        if (file.getSize() > 2 * 1024 * 1024) {
            throw new IllegalArgumentException("Dung lượng file không được vượt quá 2MB.");
        }

        // Kiểm tra định dạng (Chặn file lạ)
        String contentType = file.getContentType();
        List<String> allowedTypes = Arrays.asList("image/jpeg", "image/png", "image/gif", "image/webp");
        if (contentType == null || !allowedTypes.contains(contentType)) {
            throw new IllegalArgumentException("Chỉ chấp nhận các tệp tin hình ảnh (JPG, PNG, GIF, WEBP).");
        }

        // Tạo folder nếu chưa tồn tại
        Path root = Paths.get(uploadPath);
        if (!Files.exists(root)) {
            Files.createDirectories(root);
        }

        // Tạo tên file ngẫu nhiên để tránh trùng lập
        String fileName = UUID.randomUUID().toString() + "_" + Objects.requireNonNull(file.getOriginalFilename()).replaceAll("\\s+", "_");
        Path targetPath = root.resolve(fileName);
        
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        
        return "/uploads/feedbacks/" + fileName;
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
        
        // Chặn quay ngược hoặc nhảy cóc
        // 0: PENDING, 1: PROCESSING, 2: DONE
        int currentOrdinal = feedback.getStatus().ordinal();
        int newOrdinal = status.ordinal();

        if (newOrdinal < currentOrdinal) {
            throw new IllegalStateException("Trạng thái chỉ được đi theo chiều tiến.");
        }
        
        if (newOrdinal > currentOrdinal + 1) {
            throw new IllegalStateException("Không được phép nhảy cóc trạng thái (Ví dụ: Chờ -> Hoàn thành). Phải qua trạng thái Đang xử lý.");
        }

        if (feedback.getStatus() == Feedback.FeedbackStatus.DONE && newOrdinal != 2) {
            throw new IllegalStateException("Không thể thay đổi trạng thái của phản ánh đã hoàn thành.");
        }

        feedback.setStatus(status);
        feedback.setAdminNote(adminNote);
        feedback.setUpdatedAt(LocalDateTime.now());
        feedbackRepository.save(feedback);
    }

    public void addRating(Long id, Integer rating, String comment) {
        Feedback feedback = getFeedbackById(id);
        if (feedback.getStatus() != Feedback.FeedbackStatus.DONE) {
            throw new IllegalStateException("Chỉ có thể đánh giá sau khi phản ánh đã hoàn thành.");
        }
        feedback.setRating(rating);
        feedback.setRatingComment(comment);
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

