package KiemThu.Nhom3_Zoo.controller;

import KiemThu.Nhom3_Zoo.dto.ApartmentDTO;
import KiemThu.Nhom3_Zoo.entity.Apartment;
import KiemThu.Nhom3_Zoo.service.AdminService;
import KiemThu.Nhom3_Zoo.service.ApartmentService;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class ApartmentController {

    private final ApartmentService apartmentService;
    private final AdminService adminService;

    @GetMapping
    public String viewApartmentsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {
        
        Page<Apartment> apartments = apartmentService.getAllApartments(
                search, 
                PageRequest.of(page, size, Sort.by("roomNumber").ascending())
        );
        
        model.addAttribute("apartments", apartments);
        model.addAttribute("search", search);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", apartments.getTotalPages());
        
        // Sidebar context variables
        model.addAttribute("pendingRequestsCount", adminService.countPendingRegistrations());
        model.addAttribute("adminName", "Quản trị viên");
        
        return "admin/apartments";
    }

    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<?> addApartment(@RequestBody ApartmentDTO dto) {
        try {
            Apartment saved = apartmentService.addApartment(dto);
            return ResponseEntity.ok(Map.of("message", "Thêm căn hộ thành công!", "data", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/update/{id}")
    @ResponseBody
    public ResponseEntity<?> updateApartment(@PathVariable Long id, @RequestBody ApartmentDTO dto) {
        try {
            Apartment updated = apartmentService.updateApartment(id, dto);
            return ResponseEntity.ok(Map.of("message", "Cập nhật căn hộ thành công!", "data", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteApartment(@PathVariable Long id) {
        try {
            apartmentService.deleteApartment(id);
            return ResponseEntity.ok(Map.of("message", "Xóa căn hộ thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
