package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.dto.ApartmentOptionDTO;
import KiemThu.Nhom3_Zoo.dto.ResidentActiveRowDTO;
import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.entity.Invoice;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.entity.User;
import KiemThu.Nhom3_Zoo.exception.BusinessRuleException;
import KiemThu.Nhom3_Zoo.exception.CustomException;
import KiemThu.Nhom3_Zoo.repository.ApartmentRepository;
import KiemThu.Nhom3_Zoo.repository.InvoiceRepository;
import KiemThu.Nhom3_Zoo.repository.ResidentRepository;
import KiemThu.Nhom3_Zoo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResidentManagementService {

    public static final String MSG_UNPAID_INVOICES =
            "Cư dân vẫn còn hóa đơn chưa thanh toán. Không thể hoàn tất thủ tục trả phòng!";

    public static final String MSG_UNPAID_TRANSFER =
            "Cư dân vẫn còn hóa đơn chưa thanh toán. Không thể chuyển phòng khi còn nợ phí!";

    public static final String MSG_NEW_ROOM_OCCUPIED =
            "Phòng mới đã có người vừa đăng ký, vui lòng chọn phòng khác!";

    private final ResidentRepository residentRepository;
    private final InvoiceRepository invoiceRepository;
    private final ApartmentRepository apartmentRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public List<ApartmentOptionDTO> listEmptyApartmentsForTransfer() {
        return apartmentRepository.findByStatusOrderByRoomNumberAsc("EMPTY").stream()
                .map(a -> new ApartmentOptionDTO(
                        a.getId(),
                        a.getRoomNumber(),
                        a.getFloor(),
                        a.getArea()))
                .collect(Collectors.toList());
    }

    /**
     * Đổi phòng: kiểm tra nợ UNPAID, phòng mới phải EMPTY; cập nhật 2 căn + cư dân trong một transaction.
     */
    @Transactional
    public void transferResident(Long residentId, Long newApartmentId, String adminUsername) {
        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new CustomException("Không tìm thấy cư dân."));

        if (resident.getResidentStatus() != Resident.ResidentStatus.ACTIVE) {
            throw new BusinessRuleException("Chỉ có thể chuyển phòng cho cư dân đang ở trạng thái ACTIVE.");
        }

        Apartment oldApartment = resident.getApartment();
        if (oldApartment == null) {
            throw new BusinessRuleException("Cư dân chưa được gắn căn hộ, không thể đổi phòng.");
        }

        if (invoiceRepository.existsByResidentAndStatus(resident, Invoice.InvoiceStatus.UNPAID)) {
            throw new BusinessRuleException(MSG_UNPAID_TRANSFER);
        }

        if (newApartmentId == null || newApartmentId.equals(oldApartment.getId())) {
            throw new BusinessRuleException("Vui lòng chọn một căn hộ khác với phòng hiện tại.");
        }

        Apartment newApartment = apartmentRepository.findById(newApartmentId)
                .orElseThrow(() -> new CustomException("Không tìm thấy căn hộ mới."));

        if (!"EMPTY".equals(newApartment.getStatus())) {
            throw new BusinessRuleException(MSG_NEW_ROOM_OCCUPIED);
        }

        String oldRoomLabel = oldApartment.getRoomNumber();
        String newRoomLabel = newApartment.getRoomNumber();

        oldApartment.setStatus("EMPTY");
        apartmentRepository.save(oldApartment);

        newApartment.setStatus("OCCUPIED");
        apartmentRepository.save(newApartment);

        resident.setApartment(newApartment);
        resident.setApartmentNumber(newRoomLabel);
        residentRepository.save(resident);

        auditLogService.saveLog(adminUsername, "RESIDENT_ROOM_TRANSFER",
                "Đã chuyển cư dân " + resident.getFullName() + " từ phòng " + oldRoomLabel + " sang phòng " + newRoomLabel);
    }

    @Transactional(readOnly = true)
    public List<ResidentActiveRowDTO> listActiveResidents() {
        return residentRepository.findByResidentStatusOrderByFullNameAsc(Resident.ResidentStatus.ACTIVE)
                .stream()
                .map(this::toRow)
                .collect(Collectors.toList());
    }

    private ResidentActiveRowDTO toRow(Resident r) {
        String aptNo = r.getApartmentNumber();
        if ((aptNo == null || aptNo.isBlank()) && r.getApartment() != null) {
            aptNo = r.getApartment().getRoomNumber();
        }
        return new ResidentActiveRowDTO(
                r.getId(),
                r.getFullName(),
                r.getPhone(),
                r.getIdentityCard(),
                aptNo != null ? aptNo : "—"
        );
    }

    /**
     * Trả phòng: không còn hóa đơn UNPAID → INACTIVE, khóa user, căn hộ EMPTY, gỡ gắn căn.
     */
    @Transactional
    public void checkoutResident(Long residentId, String adminUsername) {
        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new CustomException("Không tìm thấy cư dân."));

        if (resident.getResidentStatus() != Resident.ResidentStatus.ACTIVE) {
            throw new BusinessRuleException("Cư dân không ở trạng thái đang cư trú (ACTIVE).");
        }

        if (invoiceRepository.existsByResidentAndStatus(resident, Invoice.InvoiceStatus.UNPAID)) {
            throw new BusinessRuleException(MSG_UNPAID_INVOICES);
        }

        Apartment apartment = resident.getApartment();
        if (apartment != null) {
            apartment.setStatus("EMPTY");
            apartmentRepository.save(apartment);
        }

        resident.setResidentStatus(Resident.ResidentStatus.INACTIVE);
        resident.setApartment(null);
        resident.setApartmentNumber(null);
        residentRepository.save(resident);

        // User: khóa đăng nhập (0 = không hoạt động / tương đương INACTIVE trong nghiệp vụ)
        User user = resident.getUser();
        if (user != null) {
            user.setStatus(0);
            userRepository.save(user);
        }

        auditLogService.saveLog(adminUsername, "RESIDENT_CHECKOUT",
                "Admin " + adminUsername + " đã hoàn tất thủ tục trả phòng cho cư dân " + resident.getFullName());
    }
}
