package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.Feedback;
import KiemThu.Nhom3_Zoo.entity.Resident;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    Optional<Feedback> findFirstByResidentOrderByCreatedAtDesc(Resident resident);
    List<Feedback> findAllByResidentOrderByCreatedAtDesc(Resident resident);
    List<Feedback> findByResidentOrderByCreatedAtDesc(Resident resident);
    List<Feedback> findAllByOrderByCreatedAtDesc();
    long countByStatus(Feedback.FeedbackStatus status);
    List<Feedback> findByStatusOrderByCreatedAtDesc(Feedback.FeedbackStatus status);
}
