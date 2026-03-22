package KiemThu.Nhom3_Zoo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
    
    @Min(value = 1, message = "Tầng phải từ 1 trở lên")
    private Integer floor;
    
    @Min(value = 1, message = "Diện tích phải từ 1 m2 trở lên")
    private BigDecimal area;
    
    private String status;
}
