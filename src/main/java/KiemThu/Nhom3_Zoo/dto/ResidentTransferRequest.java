package KiemThu.Nhom3_Zoo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResidentTransferRequest {
    @NotNull(message = "Vui lòng chọn căn hộ mới")
    private Long newApartmentId;
}
