package KiemThu.Nhom3_Zoo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResidentActiveRowDTO {
    private Long id;
    private String fullName;
    private String phone;
    private String identityCard;
    private String apartmentNumber;
}
