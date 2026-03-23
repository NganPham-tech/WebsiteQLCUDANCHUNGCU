package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.*;
import KiemThu.Nhom3_Zoo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AdminService {

    private final RegistrationRequestRepository registrationRequestRepository;
    private final UserRepository userRepository;
    private final ResidentRepository residentRepository;
    private final ApartmentRepository apartmentRepository;
    private final FeedbackRepository feedbackRepository;
    private final AnnouncementRepository announcementRepository;
    private final FeedbackMessageRepository feedbackMessageRepository;
    private final InvoiceRepository invoiceRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(RegistrationRequestRepository registrationRequestRepository,
                        UserRepository userRepository,
                        ResidentRepository residentRepository,
                        ApartmentRepository apartmentRepository,
                        FeedbackRepository feedbackRepository,
                        AnnouncementRepository announcementRepository,
                        FeedbackMessageRepository feedbackMessageRepository,
                        InvoiceRepository invoiceRepository,
                        PasswordEncoder passwordEncoder) {
        this.registrationRequestRepository = registrationRequestRepository;
        this.userRepository = userRepository;
        this.residentRepository = residentRepository;
        this.apartmentRepository = apartmentRepository;
        this.feedbackRepository = feedbackRepository;
        this.announcementRepository = announcementRepository;
        this.feedbackMessageRepository = feedbackMessageRepository;
        this.invoiceRepository = invoiceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public java.util.List<RegistrationRequest> getPendingRegistrations() {
        return registrationRequestRepository.findByStatus("PENDING");
    }

    // Feedback methods
    public java.util.List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }

    public Feedback getFeedbackById(Long id) {
        return feedbackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phản ánh!"));
    }

    @Transactional
    public void updateFeedbackStatus(Long feedbackId, Feedback.FeedbackStatus status) {
        Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phản ánh!"));
        feedback.setStatus(status);
        feedbackRepository.save(feedback);
    }

    @Transactional
    public void saveFeedbackMessage(Long feedbackId, String content, String adminUsername) {
        Feedback feedback = getFeedbackById(feedbackId);
        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy admin!"));
        
        FeedbackMessage message = new FeedbackMessage();
        message.setFeedback(feedback);
        message.setSender(admin);
        message.setContent(content);
        feedbackMessageRepository.save(message);
    }

    // Announcement methods
    public void saveAnnouncement(Announcement announcement) {
        announcementRepository.save(announcement);
    }

    public java.util.List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAll();
    }


    public long countPendingRegistrations() {
        return registrationRequestRepository.countByStatus("PENDING");
    }

    public long countTotalResidents() {
        return residentRepository.count();
    }

    public long countEmptyApartments() {
        return apartmentRepository.countByStatus("EMPTY");
    }

    public long countOccupiedApartments() {
        return apartmentRepository.countByStatus("OCCUPIED");
    }

    public long countPendingFeedbacks() {
        return feedbackRepository.countByStatus(Feedback.FeedbackStatus.PENDING);
    }

    /** Tổng tiền hóa đơn chưa thanh toán — trả về 0 nếu chưa có dữ liệu */
    public BigDecimal sumUnpaidInvoiceAmount() {
        BigDecimal result = invoiceRepository.sumUnpaidAmount();
        return result != null ? result : BigDecimal.ZERO;
    }

    /**
     * Doanh thu 6 tháng gần nhất (hóa đơn PAID).
     * Keys: "MM/yyyy" theo thứ tự từ cũ đến mới.
     * Values: tổng tiền, 0 nếu không có hóa đơn.
     */
    public Map<String, BigDecimal> getRevenueLastSixMonths() {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate month = today.minusMonths(i);
            BigDecimal revenue = invoiceRepository.sumPaidByMonthAndYear(
                    month.getMonthValue(), month.getYear());
            String label = String.format("%02d/%d", month.getMonthValue(), month.getYear());
            result.put(label, revenue != null ? revenue : BigDecimal.ZERO);
        }
        return result;
    }

    /**
     * Duyệt yêu cầu đăng ký.
     * Toàn bộ giao dịch sẽ rollback nếu bất kỳ bước nào thất bại.
     */
    @Transactional
    public void approveRegistration(Long requestId) {

        // 1. Tìm và kiểm tra yêu cầu đăng ký
        RegistrationRequest request = registrationRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu đăng ký với ID: " + requestId));

        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("Yêu cầu này đã được xử lý trước đó (Trạng thái: " + request.getStatus() + ")");
        }

        // 2. Tìm và kiểm tra căn hộ
        Apartment apartment = apartmentRepository.findByRoomNumber(request.getRoomNumber())
                .orElseThrow(() -> new RuntimeException("Căn hộ '" + request.getRoomNumber() + "' không tồn tại trong hệ thống!"));

        if ("OCCUPIED".equals(apartment.getStatus())) {
            throw new RuntimeException("Căn hộ '" + request.getRoomNumber() + "' đã có người ở. Không thể phê duyệt!");
        }

        // 3. Kiểm tra CCCD đã được sử dụng chưa
        if (residentRepository.findByIdentityCard(request.getIdentityCard()).isPresent()) {
            throw new RuntimeException("Số CCCD " + request.getIdentityCard() + " đã được sử dụng bởi cư dân khác!");
        }

        // 4. Kiểm tra SĐT (username) đã tồn tại chưa
        if (userRepository.findByUsername(request.getPhone()).isPresent()) {
            throw new RuntimeException("Số điện thoại " + request.getPhone() + " đã được đăng ký tài khoản!");
        }

        // 5. Tạo mới User
        User user = new User();
        user.setUsername(request.getPhone());
        user.setPassword(request.getPassword()); // Password đã được mã hóa BCrypt từ lúc đăng ký
        user.setRole("RESIDENT");
        user.setStatus(1);
        user = userRepository.save(user);

        // 6. Tạo mới Resident liên kết với User và Apartment
        Resident resident = new Resident();
        resident.setFullName(request.getFullName());
        resident.setPhone(request.getPhone());
        resident.setIdentityCard(request.getIdentityCard());
        resident.setApartment(apartment);
        resident.setApartmentNumber(request.getRoomNumber());
        resident.setUser(user);
        resident.setOwner(true);
        residentRepository.save(resident);

        // 7. *** CẬP NHẬT TRẠNG THÁI CĂN HỘ THÀNH "OCCUPIED" ***
        apartment.setStatus("OCCUPIED");
        apartmentRepository.save(apartment);

        // 8. Cập nhật trạng thái yêu cầu đăng ký thành "APPROVED"
        request.setStatus("APPROVED");
        registrationRequestRepository.save(request);
    }

    /**
     * Từ chối yêu cầu đăng ký
     */
    @Transactional
    public void rejectRegistration(Long requestId) {
        RegistrationRequest request = registrationRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu đăng ký với ID: " + requestId));

        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("Yêu cầu này đã được xử lý trước đó (Trạng thái: " + request.getStatus() + ")");
        }

        request.setStatus("REJECTED");
        registrationRequestRepository.save(request);
    }
}
