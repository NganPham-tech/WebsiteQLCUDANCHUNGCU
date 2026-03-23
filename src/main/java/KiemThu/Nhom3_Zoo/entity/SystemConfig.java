package KiemThu.Nhom3_Zoo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "system_configs")
public class SystemConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_key", unique = true, nullable = false)
    private String configKey;

    @Column(name = "config_value", nullable = false)
    private BigDecimal configValue;

    @Column(name = "description")
    private String description;

    public SystemConfig() {}

    public SystemConfig(String configKey, BigDecimal configValue, String description) {
        this.configKey = configKey;
        this.configValue = configValue;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getConfigKey() { return configKey; }
    public void setConfigKey(String configKey) { this.configKey = configKey; }
    public BigDecimal getConfigValue() { return configValue; }
    public void setConfigValue(BigDecimal configValue) { this.configValue = configValue; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
