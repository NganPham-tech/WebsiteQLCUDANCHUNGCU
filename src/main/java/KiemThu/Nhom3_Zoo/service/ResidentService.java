package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.*;
import KiemThu.Nhom3_Zoo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ResidentService {
    private final ResidentRepository residentRepository;
    private final InvoiceRepository invoiceRepository;
    private final AnnouncementRepository announcementRepository;
    private final FeedbackRepository feedbackRepository;
    private final FeedbackMessageRepository feedbackMessageRepository;
    private final UserRepository userRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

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
        return announcementRepository.findAllByPublishDateLessThanEqualOrderByPublishDateDescCreatedAtDesc(java.time.LocalDate.now());
    }

    public Optional<Feedback> getLatestFeedback(Resident resident) {
        return feedbackRepository.findFirstByResidentOrderByCreatedAtDesc(resident);
    }

    public List<Feedback> getFeedbacksByResident(Resident resident) {
        return feedbackRepository.findByResidentOrderByCreatedAtDesc(resident);
    }

    public void saveFeedback(Feedback feedback) {
        if (feedback.getTitle() == null || feedback.getTitle().trim().length() < 5) {
            throw new IllegalArgumentException("Tiêu đề phản ánh phải có ít nhất 5 ký tự.");
        }
        feedbackRepository.save(feedback);
    }

    public Optional<Feedback> getFeedbackById(Long id) {
        return feedbackRepository.findById(id);
    }

    public void saveFeedbackMessage(FeedbackMessage message) {
        feedbackMessageRepository.save(message);
    }

    @org.springframework.transaction.annotation.Transactional
    public boolean updateProfile(Resident resident, String newPhone, String newEmail) {
        if (newPhone == null || newPhone.isBlank()) {
            throw new RuntimeException("Số điện thoại không được để trống!");
        }

        String normalizedPhone = newPhone.trim();
        boolean phoneChanged = !normalizedPhone.equals(resident.getPhone());

        if (phoneChanged) {
            residentRepository.findByPhone(normalizedPhone)
                    .filter(r -> !r.getId().equals(resident.getId()))
                    .ifPresent(r -> {
                        throw new RuntimeException("Số điện thoại này đã được sử dụng!");
                    });

            User user = resident.getUser();
            if (user == null) {
                throw new RuntimeException("Không tìm thấy tài khoản của cư dân!");
            }

            userRepository.findByUsername(normalizedPhone)
                    .filter(u -> !u.getId().equals(user.getId()))
                    .ifPresent(u -> {
                        throw new RuntimeException("Số điện thoại này đã được sử dụng!");
                    });

            user.setUsername(normalizedPhone);
            userRepository.save(user);
            resident.setPhone(normalizedPhone);
        }

        resident.setEmail(newEmail);
        residentRepository.save(resident);
        return phoneChanged;
    }

    @org.springframework.transaction.annotation.Transactional
    public void changePassword(Resident resident, String oldPassword, String newPassword, String confirmPassword) {
        if (oldPassword == null || oldPassword.isBlank() || 
            newPassword == null || newPassword.isBlank() || 
            confirmPassword == null || confirmPassword.isBlank()) {
            throw new RuntimeException("Vui lòng nhập đầy đủ thông tin!");
        }

        User user = resident.getUser();
        if (user == null) {
            throw new RuntimeException("Không tìm thấy tài khoản của cư dân!");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Mật khẩu hiện tại không chính xác!");
        }

        if (newPassword.equals(oldPassword)) {
            throw new RuntimeException("Mật khẩu mới không được trùng với mật khẩu cũ!");
        }

        validatePasswordStrength(newPassword);

        if (!newPassword.equals(confirmPassword)) {
            throw new RuntimeException("Mật khẩu xác nhận không trùng khớp!");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private void validatePasswordStrength(String password) {
        String p = password.trim();
        boolean hasUpper = p.matches(".*[A-Z].*");
        boolean hasLower = p.matches(".*[a-z].*");
        boolean hasDigit = p.matches(".*[0-9].*");
        boolean hasSpecial = p.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");

        if (p.length() < 8 || !hasUpper || !hasLower || !hasDigit || !hasSpecial) {
            throw new RuntimeException("Mật khẩu phải từ 8 ký tự, bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt!");
        }
    }
}
