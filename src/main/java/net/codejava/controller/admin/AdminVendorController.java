package net.codejava.controller.admin;

import lombok.RequiredArgsConstructor;
import net.codejava.dto.VendorDto;
import net.codejava.service.admin.vendor.AdminVendorService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/vendors")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminVendorController {

    private final AdminVendorService adminVendorService;

    @GetMapping
    public ResponseEntity<List<VendorDto>> getAllVendors() {
        return ResponseEntity.ok(adminVendorService.getAllVendors());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<VendorDto>> getVendorsByStatus(@PathVariable String status) {
        return ResponseEntity.ok(adminVendorService.getVendorsByStatus(status));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<VendorDto> approveVendor(@PathVariable Long id) {
        return ResponseEntity.ok(adminVendorService.approveVendor(id));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<VendorDto> rejectVendor(@PathVariable Long id) {
        return ResponseEntity.ok(adminVendorService.rejectVendor(id));
    }

    @PutMapping("/{id}/suspend")
    public ResponseEntity<VendorDto> suspendVendor(@PathVariable Long id) {
        return ResponseEntity.ok(adminVendorService.suspendVendor(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteVendor(@PathVariable Long id) {
        adminVendorService.deleteVendor(id);
        return ResponseEntity.ok(Map.of("message", "Vendor deleted"));
    }
}
