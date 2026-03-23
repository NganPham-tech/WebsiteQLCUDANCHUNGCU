package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.dto.UpdateUserRoleRequest;
import KiemThu.Nhom3_Zoo.dto.UpdateUserStatusRequest;
import KiemThu.Nhom3_Zoo.entity.User;
import KiemThu.Nhom3_Zoo.service.AdminUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API quản lý phân quyền và trạng thái tài khoản — chỉ ADMIN.
 */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserApiController {

    private final AdminUserService adminUserService;

    @PutMapping("/{id}/role")
    public ResponseEntity<Map<String, Object>> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRoleRequest body,
            @AuthenticationPrincipal UserDetails principal) {
        User updated = adminUserService.updateRole(id, body.getRole(), principal.getUsername());
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Đã cập nhật vai trò.");
        res.put("role", updated.getRole());
        res.put("userId", updated.getId());
        return ResponseEntity.ok(res);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest body,
            @AuthenticationPrincipal UserDetails principal) {
        User updated = adminUserService.updateStatus(id, body.getStatus(), principal.getUsername());
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Đã cập nhật trạng thái tài khoản.");
        res.put("status", updated.getStatus());
        res.put("userId", updated.getId());
        return ResponseEntity.ok(res);
    }
}
