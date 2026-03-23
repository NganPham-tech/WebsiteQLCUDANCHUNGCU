package KiemThu.Nhom3_Zoo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApartmentDTO {
    private Long id;
    
    @NotBlank(message = "Số phòng không được để trống")
    private String roomNumber;

    @NotNull(message = "Tầng không được để trống")
    @Min(value = 1, message = "Tầng phải là số nguyên dương (lớn hơn 0)")
    private Integer floor;

    @NotNull(message = "Diện tích không được để trống")
    @Positive(message = "Diện tích phải là số dương (lớn hơn 0)")
    private BigDecimal area;
    
    private String status;
}
