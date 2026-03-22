package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.Announcement;
import KiemThu.Nhom3_Zoo.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAllByOrderByCreatedAtDesc();
    }

    public Announcement createAnnouncement(String title, String content, java.time.LocalDate publishDate) {
        if (publishDate == null || publishDate.isBefore(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("Ngày đăng thông báo phải là ngày hiện tại hoặc tương lai.");
        }
        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setPublishDate(publishDate);
        return announcementRepository.save(announcement);
    }

    public Announcement getLatestAnnouncement() {
        return announcementRepository.findFirstByOrderByCreatedAtDesc().orElse(null);
    }
}
