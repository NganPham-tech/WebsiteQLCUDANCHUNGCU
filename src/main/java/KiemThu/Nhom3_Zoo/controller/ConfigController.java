package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.service.ConfigService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/configs")
@PreAuthorize("hasRole('ADMIN')")
public class ConfigController {

    private final ConfigService configService;

    public ConfigController(ConfigService configService) {
        this.configService = configService;
    }

    @GetMapping
    public ResponseEntity<?> getAllConfigs() {
        return ResponseEntity.ok(configService.getAllConfigs());
    }

    @PostMapping("/update")
    public ResponseEntity<?> updateConfig(@RequestBody Map<String, Object> payload) {
        String key = (String) payload.get("configKey");
        BigDecimal value = new BigDecimal(payload.get("configValue").toString());
        
        configService.updateConfig(key, value);
        return ResponseEntity.ok(Map.of("message", "Cập nhật cấu hình thành công!"));
    }
}
