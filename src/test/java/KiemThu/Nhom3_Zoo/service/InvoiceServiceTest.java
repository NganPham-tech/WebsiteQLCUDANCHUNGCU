package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.entity.Invoice;
import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.repository.InvoiceRepository;
import KiemThu.Nhom3_Zoo.repository.ResidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InvoiceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private ResidentRepository residentRepository;

    @InjectMocks
    private InvoiceService invoiceService;

    private Apartment apartment;
    private Resident resident;
    private Invoice invoice;

    @BeforeEach
    void setUp() {
        apartment = new Apartment();
        apartment.setId(1L);
        apartment.setRoomNumber("101");

        resident = new Resident();
        resident.setId(1L);
        resident.setApartment(apartment);

        invoice = new Invoice();
        invoice.setApartment(apartment);
        invoice.setBillingMonth(3);
        invoice.setBillingYear(2026);
        invoice.setElectricityOld(100);
        invoice.setElectricityNew(110);
        invoice.setElectricityPrice(new BigDecimal("3500"));
        invoice.setWaterOld(50);
        invoice.setWaterNew(60);
        invoice.setWaterPrice(new BigDecimal("15000"));
        invoice.setServiceFee(new BigDecimal("500000"));
    }

    @Test
    void createInvoice_ValidData_Success() {
        when(invoiceRepository.findByApartmentAndBillingMonthAndBillingYear(any(), any(), any()))
                .thenReturn(Optional.empty());
        when(residentRepository.findAll()).thenReturn(Collections.singletonList(resident));
        when(invoiceRepository.save(any())).thenReturn(invoice);

        Invoice saved = invoiceService.createInvoice(invoice);

        assertNotNull(saved);
        verify(invoiceRepository, times(1)).save(any());
    }

    @Test
    void createInvoice_NegativeElectricityPrice_ThrowsException() {
        invoice.setElectricityPrice(new BigDecimal("-1"));
        
        Exception exception = assertThrows(RuntimeException.class, () -> invoiceService.createInvoice(invoice));
        assertEquals("Đơn giá điện phải là số dương!", exception.getMessage());
    }

    @Test
    void createInvoice_DecreasingElectricityIndex_ThrowsException() {
        invoice.setElectricityNew(90); // < electricityOld (100)
        
        Exception exception = assertThrows(RuntimeException.class, () -> invoiceService.createInvoice(invoice));
        assertEquals("Chỉ số điện mới phải lớn hơn hoặc bằng chỉ số cũ!", exception.getMessage());
    }

    @Test
    void createInvoice_ZeroServiceFee_ThrowsException() {
        invoice.setServiceFee(BigDecimal.ZERO);
        
        Exception exception = assertThrows(RuntimeException.class, () -> invoiceService.createInvoice(invoice));
        assertEquals("Phí dịch vụ phải là số dương!", exception.getMessage());
    }
}
