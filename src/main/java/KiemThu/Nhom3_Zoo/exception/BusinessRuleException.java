package KiemThu.Nhom3_Zoo.exception;

/**
 * Vi phạm quy tắc nghiệp vụ (trả về 400 + message cho FE/Ajax).
 */
public class BusinessRuleException extends CustomException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
