package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.entity.Resident;
import KiemThu.Nhom3_Zoo.repository.ResidentRepository;
import KiemThu.Nhom3_Zoo.service.AdminService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/residents")
public class ResidentAdminController {

    private final ResidentRepository residentRepository;
    private final AdminService adminService;

    public ResidentAdminController(ResidentRepository residentRepository, AdminService adminService) {
        this.residentRepository = residentRepository;
        this.adminService = adminService;
    }

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {
        
        Page<Resident> residents;
        if (search != null && !search.isEmpty()) {
            residents = residentRepository.findByFullNameContainingIgnoreCaseOrPhoneContainingOrIdentityCardContaining(
                    search, search, search, PageRequest.of(page, size, Sort.by("fullName").ascending()));
        } else {
            residents = residentRepository.findAll(PageRequest.of(page, size, Sort.by("fullName").ascending()));
        }

        model.addAttribute("residents", residents);
        model.addAttribute("search", search);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", residents.getTotalPages());
        
        // Sidebar context
        model.addAttribute("pendingRequestsCount", adminService.countPendingRegistrations());
        model.addAttribute("adminName", "Quản trị viên");

        return "admin/residents";
    }

    @GetMapping("/api/search")
    @ResponseBody
    public org.springframework.http.ResponseEntity<?> apiSearch(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<Resident> residents;
        if (keyword != null && !keyword.isEmpty()) {
            residents = residentRepository.findByFullNameContainingIgnoreCaseOrPhoneContainingOrIdentityCardContaining(
                    keyword, keyword, keyword, PageRequest.of(page, size, Sort.by("fullName").ascending()));
        } else {
            residents = residentRepository.findAll(PageRequest.of(page, size, Sort.by("fullName").ascending()));
        }
        return org.springframework.http.ResponseEntity.ok(residents);
    }
}
