package net.codejava.service.admin.adminProduct;

import net.codejava.dto.ProductDto;

import java.io.IOException;
import java.util.List;

public interface AdminProductService {

    ProductDto addProduct(ProductDto productDto) throws IOException;

    List<ProductDto> getAllProducts();
    List<ProductDto> getAllProductByName(String name);
    Boolean deleteProduct(Long id);
    Boolean forceDeleteProduct(Long id);
    public ProductDto getProductById(Long productId);
    public ProductDto updateProduct(Long productId, ProductDto productDto) throws IOException;
}
