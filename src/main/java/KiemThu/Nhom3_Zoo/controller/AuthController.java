package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.dto.RegistrationRequestDTO;
import KiemThu.Nhom3_Zoo.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller xử lý đăng ký và đăng nhập
 */
@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Hiển thị trang đăng ký
     */
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("registrationRequest", new RegistrationRequestDTO());
        return "auth/register";
    }

    /**
     * Xử lý gửi form đăng ký
     */
    @PostMapping("/register")
    public String handleRegister(@jakarta.validation.Valid @ModelAttribute("registrationRequest") RegistrationRequestDTO request, 
                               org.springframework.validation.BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        
        try {
            authService.submitRegistration(request);
            return "redirect:/auth/login?success";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    /**
     * Hiển thị trang đăng nhập (chung cho cả User và Admin)
     */
    @GetMapping({"/login", "/admin/login"})
    public String showLoginForm() {
        return "auth/login";
    }
}
