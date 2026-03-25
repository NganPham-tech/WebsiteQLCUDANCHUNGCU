package KiemThu.Nhom3_Zoo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

public class NotificationDTO {
    private String message;
    private String link;
    private LocalDateTime time;
    private boolean isUnread;

    public NotificationDTO() {}

    public NotificationDTO(String message, String link, LocalDateTime time, boolean isUnread) {
        this.message = message;
        this.link = link;
        this.time = time;
        this.isUnread = isUnread;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public LocalDateTime getTime() { return time; }
    public void setTime(LocalDateTime time) { this.time = time; }
    public boolean isUnread() { return isUnread; }
    public void setUnread(boolean unread) { isUnread = unread; }
}
