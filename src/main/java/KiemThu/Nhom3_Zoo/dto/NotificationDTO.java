package KiemThu.Nhom3_Zoo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {
    private String message;
    private String link;
    private LocalDateTime time;
    private boolean isUnread;
}
