package net.codejava.controller.admin;

import net.codejava.dto.ProductDto;
import net.codejava.exceptions.ValidationException;
import net.codejava.service.admin.adminProduct.AdminProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class AdminProductController {

    private final AdminProductService adminProductService;

@PostMapping(value = "/product", consumes = "multipart/form-data")
public ResponseEntity<?> addProduct(
  @RequestParam("name") String name,
  @RequestParam("price") Double price,
  @RequestParam("description") String description,
  @RequestParam("categoryId") Long categoryId,
  @RequestPart("img") MultipartFile img
) {
  try {
    ProductDto dto = new ProductDto();
    dto.setName(name);
    dto.setPrice(price);
    dto.setDescription(description);
    dto.setCategoryId(categoryId);
    dto.setImg(img);
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(adminProductService.addProduct(dto));
  } catch (IOException e) {
    return ResponseEntity.badRequest()
      .body("Error saving product image: " + e.getMessage());
  } catch (Exception e) {
    return ResponseEntity.badRequest()
      .body("Error adding product: " + e.getMessage());
  }
}

    // Add other methods like getAllProducts, update, delete based on service
    @GetMapping("/products")
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        return ResponseEntity.ok(adminProductService.getAllProducts());
    }

    @GetMapping("/product/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        ProductDto product = adminProductService.getProductById(id);
        if (product != null) {
            return ResponseEntity.ok(product);
        }
        return ResponseEntity.notFound().build();
    }

@PutMapping(value = "/product/{id}", consumes = "multipart/form-data")
public ResponseEntity<?> updateProduct(
  @PathVariable Long id,
  @RequestParam("name") String name,
  @RequestParam("price") Double price,
  @RequestParam("description") String description,
  @RequestParam("categoryId") Long categoryId,
  @RequestPart(value = "img", required = false) MultipartFile img
) {
  try {
    ProductDto dto = new ProductDto();
    dto.setName(name);
    dto.setPrice(price);
    dto.setDescription(description);
    dto.setCategoryId(categoryId);
    dto.setImg(img);
    ProductDto updated = adminProductService.updateProduct(id, dto);
    if (updated != null) {
      return ResponseEntity.ok(updated);
    }
    return ResponseEntity.notFound().build();
  } catch (IOException e) {
    return ResponseEntity.badRequest().body("Error updating image: " + e.getMessage());
  } catch (Exception e) {
    return ResponseEntity.badRequest().body("Error updating product: " + e.getMessage());
  }
}

    @DeleteMapping("/product/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            boolean deleted = adminProductService.deleteProduct(id);
            if (deleted) {
                return ResponseEntity.ok().build();
            }
            return ResponseEntity.notFound().build();
        } catch (ValidationException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        }
    }

    @DeleteMapping("/product/{id}/force")
    public ResponseEntity<?> forceDeleteProduct(@PathVariable Long id) {
        boolean deleted = adminProductService.forceDeleteProduct(id);
        if (deleted) {
            return ResponseEntity.ok("Product archived");
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/search/{name}")
    public ResponseEntity<List<ProductDto>> searchProducts(@PathVariable String name) {
        return ResponseEntity.ok(adminProductService.getAllProductByName(name));
    }
}

