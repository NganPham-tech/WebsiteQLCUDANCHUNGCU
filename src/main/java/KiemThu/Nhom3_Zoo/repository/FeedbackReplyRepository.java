package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.Feedback;
import KiemThu.Nhom3_Zoo.entity.FeedbackReply;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeedbackReplyRepository extends JpaRepository<FeedbackReply, Long> {
    List<FeedbackReply> findAllByFeedbackOrderByCreatedAtAsc(Feedback feedback);
}
