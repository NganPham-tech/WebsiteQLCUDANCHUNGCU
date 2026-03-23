package KiemThu.Nhom3_Zoo.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Xử lý 403: không để trình duyệt hiện trang trắng — chuyển hướng có kiểm soát kèm tham số để hiển thị Toast.
 */
@Component
public class LuxuryAccessDeniedHandler implements AccessDeniedHandler {

    public static final String ACCESS_DENIED_QUERY = "accessDenied=1";

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            String target = request.getContextPath() + "/auth/login?error=forbidden";
            response.sendRedirect(response.encodeRedirectURL(target));
            return;
        }

        boolean isResident = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_RESIDENT".equals(a.getAuthority()));
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));

        if (isResident) {
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + "/resident/home?" + ACCESS_DENIED_QUERY));
            return;
        }
        if (isAdmin) {
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + "/admin/dashboard?" + ACCESS_DENIED_QUERY));
            return;
        }

        response.sendRedirect(response.encodeRedirectURL(
                request.getContextPath() + "/auth/login?error=forbidden"));
    }
}
