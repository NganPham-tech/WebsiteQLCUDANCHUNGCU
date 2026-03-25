package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.Invoice;
import KiemThu.Nhom3_Zoo.entity.SystemConfig;
import KiemThu.Nhom3_Zoo.repository.InvoiceRepository;
import KiemThu.Nhom3_Zoo.repository.SystemConfigRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

import jakarta.annotation.PostConstruct;

@Service
public class ConfigService {

    private final SystemConfigRepository configRepository;
    private final InvoiceRepository invoiceRepository;

    public ConfigService(SystemConfigRepository configRepository, InvoiceRepository invoiceRepository) {
        this.configRepository = configRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @PostConstruct
    public void initConfigs() {
        if (configRepository.count() == 0) {
            configRepository.save(new SystemConfig("ELECTRICITY_PRICE", new BigDecimal("3000"), "Đơn giá điện (đ/kWh)"));
            configRepository.save(new SystemConfig("WATER_PRICE", new BigDecimal("10000"), "Đơn giá nước (đ/m³)"));
            configRepository.save(new SystemConfig("SERVICE_FEE_PRICE", new BigDecimal("50000"), "Phí dịch vụ/quản lý (đ)"));
        }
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

        // Cập nhật lại tất cả hóa đơn chưa thanh toán theo giá mới
        updateUnpaidInvoices(key, value);
    }

    private void updateUnpaidInvoices(String key, BigDecimal newValue) {
        List<Invoice> unpaidInvoices = invoiceRepository.findByStatusOrderByBillingYearDescBillingMonthDesc(Invoice.InvoiceStatus.UNPAID);
        
        for (Invoice invoice : unpaidInvoices) {
            boolean changed = false;
            
            // So khớp với key để cập nhật từng loại giá cụ thể
            if ("ELECTRICITY_PRICE".equals(key) || "ELECTRICITY".equals(key)) {
                invoice.setElectricityPrice(newValue);
                changed = true;
            } else if ("WATER_PRICE".equals(key) || "WATER".equals(key)) {
                invoice.setWaterPrice(newValue);
                changed = true;
            } else if ("SERVICE_FEE_PRICE".equals(key) || "SERVICE_FEE".equals(key)) {
                invoice.setServiceFee(newValue);
                changed = true;
            }

            if (changed) {
                invoice.calculateAmount();
                invoiceRepository.save(invoice);
            }
        }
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
