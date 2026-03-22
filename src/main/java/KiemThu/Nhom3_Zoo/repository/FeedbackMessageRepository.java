package KiemThu.Nhom3_Zoo.repository;

import KiemThu.Nhom3_Zoo.entity.FeedbackMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedbackMessageRepository extends JpaRepository<FeedbackMessage, Long> {
}
