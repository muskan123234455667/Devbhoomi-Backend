package net.codejava.controller.customer;

import net.codejava.dto.ProductDetailDto;
import net.codejava.dto.ProductDto;
import net.codejava.service.customer.CustomerProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class CustomerProductController {

    private final CustomerProductService customerProductService;

    @GetMapping("/products")
    public ResponseEntity<List<ProductDto>> getAllProducts() {

        List<ProductDto> productDtos = customerProductService.getAllProducts();

        return ResponseEntity.ok(productDtos);
    }

    @GetMapping("/search/{name}")
    public ResponseEntity<List<ProductDto>> getAllProductByName(@PathVariable String name){

        List<ProductDto> productDtos = customerProductService.getAllProductByName(name);

        return ResponseEntity.ok(productDtos);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ProductDetailDto> getProductDetailById(@PathVariable Long productId) {
        ProductDetailDto productDetailDto = customerProductService.getProductDetailById(productId);

        if (productDetailDto == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(productDetailDto);
    }
    @GetMapping("/product/{productId}/recommendations")
    public ResponseEntity<List<ProductDto>> getRecommendedProducts(@PathVariable Long productId) {
        List<ProductDto> productDtos = customerProductService.getRecommendedProducts(productId);
        return ResponseEntity.ok(productDtos);
    }
}
