package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.SystemConfig;
import KiemThu.Nhom3_Zoo.repository.SystemConfigRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ConfigService {

    private final SystemConfigRepository configRepository;

    public ConfigService(SystemConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    public List<SystemConfig> getAllConfigs() {
        return configRepository.findAll();
    }

    @Transactional
    public void updateConfig(String key, BigDecimal value) {
        SystemConfig config = configRepository.findByConfigKey(key)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cấu hình: " + key));
        config.setConfigValue(value);
        configRepository.save(config);
    }

    public BigDecimal getElectricityPrice() {
        return getConfigValue("ELECTRICITY_PRICE", new BigDecimal("3000"));
    }

    public BigDecimal getWaterPrice() {
        return getConfigValue("WATER_PRICE", new BigDecimal("10000"));
    }

    public BigDecimal getServiceFeePrice() {
        return getConfigValue("SERVICE_FEE_PRICE", new BigDecimal("50000"));
    }

    private BigDecimal getConfigValue(String key, BigDecimal defaultValue) {
        return configRepository.findByConfigKey(key)
                .map(SystemConfig::getConfigValue)
                .orElse(defaultValue);
    }
}
