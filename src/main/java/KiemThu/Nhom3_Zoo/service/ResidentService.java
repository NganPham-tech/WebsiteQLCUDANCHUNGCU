package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.*;
import KiemThu.Nhom3_Zoo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ResidentService {
    private final ResidentRepository residentRepository;
    private final InvoiceRepository invoiceRepository;
    private final AnnouncementRepository announcementRepository;
    private final FeedbackRepository feedbackRepository;
    private final FeedbackMessageRepository feedbackMessageRepository;
    private final UserRepository userRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public ResidentService(ResidentRepository residentRepository,
                           InvoiceRepository invoiceRepository,
                           AnnouncementRepository announcementRepository,
                           FeedbackRepository feedbackRepository,
                           FeedbackMessageRepository feedbackMessageRepository,
                           UserRepository userRepository,
                           org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        this.residentRepository = residentRepository;
        this.invoiceRepository = invoiceRepository;
        this.announcementRepository = announcementRepository;
        this.feedbackRepository = feedbackRepository;
        this.feedbackMessageRepository = feedbackMessageRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<Resident> findByPhone(String phone) {
        return residentRepository.findByPhone(phone);
    }

    public Optional<Invoice> getLatestUnpaidInvoice(Resident resident) {
        return invoiceRepository.findFirstByResidentAndStatusOrderByBillingYearDescBillingMonthDesc(
                resident, Invoice.InvoiceStatus.UNPAID);
    }

    public Optional<Announcement> getLatestAnnouncement() {
        return announcementRepository.findFirstByOrderByCreatedAtDesc();
    }

    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Feedback> getLatestFeedback(Resident resident) {
        return feedbackRepository.findFirstByResidentOrderByCreatedAtDesc(resident);
    }

    public List<Feedback> getFeedbacksByResident(Resident resident) {
        return feedbackRepository.findByResidentOrderByCreatedAtDesc(resident);
    }

    public void saveFeedback(Feedback feedback) {
        feedbackRepository.save(feedback);
    }

    public Optional<Feedback> getFeedbackById(Long id) {
        return feedbackRepository.findById(id);
    }

    public void saveFeedbackMessage(FeedbackMessage message) {
        feedbackMessageRepository.save(message);
    }

    @org.springframework.transaction.annotation.Transactional
    public void updateProfile(Resident resident, String newPhone, String newEmail) {
        // Ràng buộc định dạng SĐT (Đúng 10 số, không ký tự lạ)
        if (newPhone == null || !newPhone.matches("^\\d{10}$")) {
            throw new RuntimeException("Số điện thoại phải đủ 10 chữ số và không chứa ký tự lạ!");
        }
        
        // Ràng buộc định dạng Email (Phải có đuôi @gmail.com)
        if (newEmail == null || !newEmail.matches("^[A-Za-z0-9._%+-]+@gmail\\.com$")) {
            throw new RuntimeException("Email phải đúng định dạng và có đuôi @gmail.com (ví dụ: name@gmail.com)!");
        }

        if (!resident.getPhone().equals(newPhone)) {
            if (residentRepository.findByPhone(newPhone).isPresent()) {
                throw new RuntimeException("Số điện thoại này đã được sử dụng!");
            }
            User user = resident.getUser();
            user.setUsername(newPhone);
            userRepository.save(user);
        }
        resident.setPhone(newPhone);
        resident.setEmail(newEmail);
        residentRepository.save(resident);
    }

    @org.springframework.transaction.annotation.Transactional
    public void changePassword(Resident resident, String oldPassword, String newPassword) {
        User user = resident.getUser();
        
        // Kiểm tra mật khẩu cũ
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Mật khẩu cũ không chính xác!");
        }

        // Ràng buộc mật khẩu mới không được trùng mật khẩu cũ
        if (oldPassword.equals(newPassword)) {
            throw new RuntimeException("Mật khẩu mới không được trùng với mật khẩu cũ!");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}
