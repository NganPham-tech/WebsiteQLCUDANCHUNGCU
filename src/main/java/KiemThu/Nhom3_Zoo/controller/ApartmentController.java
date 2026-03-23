package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.dto.ApartmentDTO;
import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.service.AdminService;
import KiemThu.Nhom3_Zoo.service.ApartmentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/admin/apartments")
public class ApartmentController {

    private final ApartmentService apartmentService;
    private final AdminService adminService;

    public ApartmentController(ApartmentService apartmentService, AdminService adminService) {
        this.apartmentService = apartmentService;
        this.adminService = adminService;
    }

    @GetMapping
    public String viewApartmentsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String building,
            Model model) {
        
        Page<Apartment> apartments = apartmentService.getAllApartments(
                search, 
                building,
                PageRequest.of(page, size, Sort.by("roomNumber").ascending())
        );
        
        model.addAttribute("apartments", apartments);
        model.addAttribute("search", search);
        model.addAttribute("building", building);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", apartments.getTotalPages());
        
        // Sidebar context variables
        model.addAttribute("pendingRequestsCount", adminService.countPendingRegistrations());
        model.addAttribute("adminName", "Quản trị viên");
        
        return "admin/apartments";
    }

    @GetMapping("/search")
    @ResponseBody
    public ResponseEntity<?> searchApartments(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String building,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        Page<Apartment> apartments = apartmentService.getAllApartments(
                keyword, 
                building,
                PageRequest.of(page, size, Sort.by("roomNumber").ascending())
        );
        return ResponseEntity.ok(apartments);
    }

    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<?> addApartment(@Valid @RequestBody ApartmentDTO dto) {
        Apartment saved = apartmentService.addApartment(dto);
        return ResponseEntity.ok(Map.of("message", "Thêm căn hộ thành công!", "data", saved));
    }

    @PutMapping("/update/{id}")
    @ResponseBody
    public ResponseEntity<?> updateApartment(@PathVariable Long id, @Valid @RequestBody ApartmentDTO dto) {
        Apartment updated = apartmentService.updateApartment(id, dto);
        return ResponseEntity.ok(Map.of("message", "Cập nhật căn hộ thành công!", "data", updated));
    }

    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteApartment(@PathVariable Long id) {
        apartmentService.deleteApartment(id);
        return ResponseEntity.ok(Map.of("message", "Xóa căn hộ thành công!"));
    }
}
