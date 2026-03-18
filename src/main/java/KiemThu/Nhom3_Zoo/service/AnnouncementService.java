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

    public Announcement createAnnouncement(String title, String content) {
        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setContent(content);
        return announcementRepository.save(announcement);
    }

    public Announcement getLatestAnnouncement() {
        return announcementRepository.findFirstByOrderByCreatedAtDesc().orElse(null);
    }
}
