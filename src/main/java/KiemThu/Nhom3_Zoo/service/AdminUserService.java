package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.dto.UserAdminRowDTO;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.entity.User;
import KiemThu.Nhom3_Zoo.exception.CustomException;
import KiemThu.Nhom3_Zoo.repository.ResidentRepository;
import KiemThu.Nhom3_Zoo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private static final String SELF_PROTECT_MESSAGE = "Bạn không thể tự khóa hoặc hạ quyền của chính mình";

    private final UserRepository userRepository;
    private final ResidentRepository residentRepository;
    private final AuditLogService auditLogService;

    public Long getUserIdByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(User::getId)
                .orElseThrow(() -> new CustomException("Không tìm thấy tài khoản đăng nhập."));
    }

    @Transactional(readOnly = true)
    public List<UserAdminRowDTO> listAllUsers() {
        return userRepository.findAll().stream()
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .map(this::toRow)
                .collect(Collectors.toList());
    }

    /**
     * Danh sách user cho trang admin: tìm theo họ tên (cư dân) hoặc SĐT (username), lọc vai trò / trạng thái.
     */
    @Transactional(readOnly = true)
    public List<UserAdminRowDTO> listUsersFiltered(String keyword, String roleFilter, String statusFilter) {
        String kw = keyword != null ? keyword.trim() : "";
        boolean useKeyword = !kw.isEmpty();

        String role = "";
        if (roleFilter != null && !roleFilter.isBlank() && !"ALL".equalsIgnoreCase(roleFilter)) {
            role = roleFilter.trim().toUpperCase();
        }

        Integer st = null;
        if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter)) {
            st = "1".equals(statusFilter.trim()) ? 1 : 0;
        }

        return userRepository.searchForAdmin(useKeyword, kw, role, st).stream()
                .map(this::toRow)
                .collect(Collectors.toList());
    }

    private UserAdminRowDTO toRow(User user) {
        String fullName = residentRepository.findByUser_Id(user.getId())
                .map(Resident::getFullName)
                .orElse("—");
        return new UserAdminRowDTO(
                user.getId(),
                user.getUsername(),
                fullName,
                user.getRole(),
                user.getStatus()
        );
    }

    @Transactional
    public User updateRole(Long targetUserId, String newRole, String currentAdminUsername) {
        User current = userRepository.findByUsername(currentAdminUsername)
                .orElseThrow(() -> new CustomException("Không tìm thấy tài khoản đăng nhập."));
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new CustomException("Không tìm thấy người dùng."));

        String normalized = normalizeRole(newRole);
        assertNotSelfDemote(current.getId(), target.getId(), normalized);

        target.setRole(normalized);
        return userRepository.save(target);
    }

    @Transactional
    public User updateStatus(Long targetUserId, Integer newStatus, String currentAdminUsername) {
        User current = userRepository.findByUsername(currentAdminUsername)
                .orElseThrow(() -> new CustomException("Không tìm thấy tài khoản đăng nhập."));
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new CustomException("Không tìm thấy người dùng."));

        int s = normalizeStatus(newStatus);
        assertNotSelfLock(current.getId(), target.getId(), s);

        int oldStatus = target.getStatus() != null ? target.getStatus() : 1;
        target.setStatus(s);
        User saved = userRepository.save(target);
        auditLogService.saveLog(currentAdminUsername, "USER_STATUS_UPDATE",
                "User #" + saved.getId() + " (" + saved.getUsername() + "): trạng thái "
                        + (oldStatus == 1 ? "hoạt động" : "khóa") + " → "
                        + (s == 1 ? "hoạt động" : "khóa"));
        return saved;
    }

    private void assertNotSelfDemote(Long currentUserId, Long targetUserId, String newRole) {
        if (currentUserId.equals(targetUserId) && "RESIDENT".equalsIgnoreCase(newRole)) {
            throw new CustomException(SELF_PROTECT_MESSAGE);
        }
    }

    private void assertNotSelfLock(Long currentUserId, Long targetUserId, int newStatus) {
        if (currentUserId.equals(targetUserId) && newStatus == 0) {
            throw new CustomException(SELF_PROTECT_MESSAGE);
        }
    }

    private String normalizeRole(String role) {
        if (role == null) {
            throw new CustomException("Vai trò không hợp lệ.");
        }
        String r = role.trim().toUpperCase();
        if (!"ADMIN".equals(r) && !"RESIDENT".equals(r)) {
            throw new CustomException("Vai trò chỉ được phép là ADMIN hoặc RESIDENT.");
        }
        return r;
    }

    private int normalizeStatus(Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new CustomException("Trạng thái chỉ được phép là 0 (khóa) hoặc 1 (hoạt động).");
        }
        return status;
    }
}
