package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.dto.ResidentTransferRequest;
import KiemThu.Nhom3_Zoo.service.AdminService;
import KiemThu.Nhom3_Zoo.service.ResidentManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API quản lý yêu cầu đăng ký & cư dân (Ajax, không reload trang).
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminResidentsApiController {

    private final AdminService adminService;
    private final ResidentManagementService residentManagementService;

    @GetMapping("/residents/active")
    public ResponseEntity<Map<String, Object>> listActiveResidents() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("items", residentManagementService.listActiveResidents());
        return ResponseEntity.ok(body);
    }

    /** Danh sách căn đang trống (EMPTY) — dropdown đổi phòng */
    @GetMapping("/apartments/available")
    public ResponseEntity<Map<String, Object>> getAvailableApartments() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("items", residentManagementService.listEmptyApartmentsForTransfer());
        return ResponseEntity.ok(body);
    }

    @PostMapping("/residents/{id}/transfer")
    public ResponseEntity<Map<String, Object>> transferResident(
            @PathVariable Long id,
            @Valid @RequestBody ResidentTransferRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        residentManagementService.transferResident(id, request.getNewApartmentId(), principal.getUsername());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Đã chuyển phòng thành công.");
        return ResponseEntity.ok(body);
    }

    @PostMapping("/residents/{id}/checkout")
    public ResponseEntity<Map<String, Object>> checkoutResident(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        residentManagementService.checkoutResident(id, principal.getUsername());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Đã xử lý trả phòng thành công.");
        return ResponseEntity.ok(body);
    }

    @PostMapping("/registrations/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveRegistration(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        adminService.approveRegistration(id, principal.getUsername());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Đã phê duyệt và cấp tài khoản cho cư dân thành công!");
        return ResponseEntity.ok(body);
    }

    @PostMapping("/registrations/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectRegistration(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        adminService.rejectRegistration(id, principal.getUsername());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Đã từ chối yêu cầu đăng ký.");
        return ResponseEntity.ok(body);
    }
}
