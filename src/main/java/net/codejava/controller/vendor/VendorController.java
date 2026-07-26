package net.codejava.controller.vendor;

import lombok.RequiredArgsConstructor;
import net.codejava.dto.*;
import net.codejava.exceptions.ValidationException;
import net.codejava.service.vendor.VendorService;
import net.codejava.utils.AppUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vendor")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class VendorController {

    private final VendorService vendorService;

    // ─── Registration & Profile ──────────────────────────────────────────────

    @PostMapping("/register")
    public ResponseEntity<?> registerVendor(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @RequestBody VendorRegisterRequest request) {
        try {
            VendorDto dto = vendorService.registerVendor(userDetails.getId(), request);
            return ResponseEntity.status(HttpStatus.CREATED).body(dto);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/profile")
    @PreAuthorize("hasAnyRole('VENDOR','CUSTOMER','ADMIN')")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal AppUserDetails userDetails) {
        try {
            return ResponseEntity.ok(vendorService.getVendorProfile(userDetails.getId()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<?> updateProfile(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @RequestBody VendorRegisterRequest request) {
        return ResponseEntity.ok(vendorService.updateVendorProfile(userDetails.getId(), request));
    }

    // ─── Products ────────────────────────────────────────────────────────────

    @PostMapping(value = "/product", consumes = "multipart/form-data")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<?> addProduct(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @RequestParam("name") String name,
            @RequestParam("price") Double price,
            @RequestParam("description") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestPart("img") MultipartFile img) {
        try {
            ProductDto dto = new ProductDto();
            dto.setName(name); dto.setPrice(price);
            dto.setDescription(description); dto.setCategoryId(categoryId); dto.setImg(img);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(vendorService.addProduct(userDetails.getId(), dto));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Image upload error"));
        }
    }

    @PutMapping(value = "/product/{id}", consumes = "multipart/form-data")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<?> updateProduct(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam("price") Double price,
            @RequestParam("description") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestPart(value = "img", required = false) MultipartFile img) {
        try {
            ProductDto dto = new ProductDto();
            dto.setName(name); dto.setPrice(price);
            dto.setDescription(description); dto.setCategoryId(categoryId); dto.setImg(img);
            return ResponseEntity.ok(vendorService.updateProduct(userDetails.getId(), id, dto));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Image upload error"));
        }
    }

    @DeleteMapping("/product/{id}")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<?> deleteProduct(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long id) {
        try {
            boolean deleted = vendorService.deleteProduct(userDetails.getId(), id);
            if (deleted) return ResponseEntity.ok(Map.of("message", "Product deleted"));
            return ResponseEntity.notFound().build();
        } catch (ValidationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/product/{id}/force")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<?> forceDeleteProduct(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long id) {
        try {
            boolean deleted = vendorService.forceDeleteProduct(userDetails.getId(), id);
            if (deleted) return ResponseEntity.ok(Map.of("message", "Product archived"));
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/products")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<List<ProductDto>> getMyProducts(
            @AuthenticationPrincipal AppUserDetails userDetails) {
        return ResponseEntity.ok(vendorService.getMyProducts(userDetails.getId()));
    }

    // ─── Orders ──────────────────────────────────────────────────────────────

    @GetMapping("/orders")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<?> getVendorOrders(
            @AuthenticationPrincipal AppUserDetails userDetails) {
        try {
            return ResponseEntity.ok(vendorService.getVendorOrders(userDetails.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/order/{orderId}/{status}")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<?> updateOrderStatus(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long orderId,
            @PathVariable String status) {
        try {
            vendorService.updateOrderStatus(userDetails.getId(), orderId, status);
            return ResponseEntity.ok(Map.of("message", "Order status updated to " + status));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ─── Coupons ─────────────────────────────────────────────────────────────

    @GetMapping("/coupons")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<?> getVendorCoupons(
            @AuthenticationPrincipal AppUserDetails userDetails) {
        try {
            return ResponseEntity.ok(vendorService.getVendorCoupons(userDetails.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/coupon")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<?> addVendorCoupon(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @RequestBody CouponDto dto) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(vendorService.addVendorCoupon(userDetails.getId(), dto));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ─── Analytics ───────────────────────────────────────────────────────────

    @GetMapping("/analytics")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<?> getAnalytics(
            @AuthenticationPrincipal AppUserDetails userDetails) {
        try {
            return ResponseEntity.ok(vendorService.getVendorAnalytics(userDetails.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", e.getMessage()));
        }
    }
}
