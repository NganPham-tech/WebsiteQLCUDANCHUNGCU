package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.Feedback;
import KiemThu.Nhom3_Zoo.entity.FeedbackReply;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeedbackReplyRepository extends JpaRepository<FeedbackReply, Long> {
    List<FeedbackReply> findAllByFeedbackOrderByCreatedAtAsc(Feedback feedback);
    long countByIsReadFalseAndSenderRole(FeedbackReply.SenderRole role);
    
    @org.springframework.data.jpa.repository.Query("SELECT COUNT(r) FROM FeedbackReply r WHERE r.feedback.resident = :resident AND r.isRead = false AND r.senderRole = :role")
    long countUnreadForResident(@org.springframework.data.repository.query.Param("resident") KiemThu.Nhom3_Zoo.entity.Resident resident, @org.springframework.data.repository.query.Param("role") FeedbackReply.SenderRole role);

    List<FeedbackReply> findByIsReadFalseAndSenderRoleOrderByCreatedAtDesc(FeedbackReply.SenderRole role);

    @org.springframework.data.jpa.repository.Query("SELECT r FROM FeedbackReply r WHERE r.feedback.resident = :resident AND r.isRead = false AND r.senderRole = :role ORDER BY r.createdAt DESC")
    List<FeedbackReply> findUnreadForResident(@org.springframework.data.repository.query.Param("resident") KiemThu.Nhom3_Zoo.entity.Resident resident, @org.springframework.data.repository.query.Param("role") FeedbackReply.SenderRole role);

    @org.springframework.data.jpa.repository.Modifying
    @jakarta.transaction.Transactional
    @org.springframework.data.jpa.repository.Query("UPDATE FeedbackReply r SET r.isRead = true WHERE r.senderRole = :role AND r.isRead = false")
    void markAllAsReadByRole(@org.springframework.data.repository.query.Param("role") FeedbackReply.SenderRole role);

    @org.springframework.data.jpa.repository.Modifying
    @jakarta.transaction.Transactional
    @org.springframework.data.jpa.repository.Query("UPDATE FeedbackReply r SET r.isRead = true WHERE r.feedback.resident = :resident AND r.senderRole = :role AND r.isRead = false")
    void markAllAsReadForResident(@org.springframework.data.repository.query.Param("resident") KiemThu.Nhom3_Zoo.entity.Resident resident, @org.springframework.data.repository.query.Param("role") FeedbackReply.SenderRole role);
}
