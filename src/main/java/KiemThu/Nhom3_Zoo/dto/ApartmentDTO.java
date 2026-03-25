package KiemThu.Nhom3_Zoo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

public class ApartmentDTO {
    private Long id;
    
    @NotBlank(message = "Số phòng không được để trống")
    private String roomNumber;
    
    @Min(value = 1, message = "Tầng phải từ 1 trở lên")
    private Integer floor;
    
    @Min(value = 1, message = "Diện tích phải từ 1 m2 trở lên")
    private BigDecimal area;
    
    private String status;

    public ApartmentDTO() {}

    public ApartmentDTO(Long id, String roomNumber, Integer floor, BigDecimal area, String status) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.area = area;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }
    public BigDecimal getArea() { return area; }
    public void setArea(BigDecimal area) { this.area = area; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
