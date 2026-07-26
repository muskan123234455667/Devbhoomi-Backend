package net.codejava.service.customer;

import net.codejava.dto.ProductDetailDto;
import net.codejava.dto.ProductDto;
import java.util.List;

public interface CustomerProductService {

    List<ProductDto> getAllProducts();

    List<ProductDto> getAllProductByName(String name);

    List<ProductDto> searchProductByTitle(String name);
    ProductDetailDto getProductDetailById(Long productId);

    List<ProductDto> getRecommendedProducts(Long productId);
}