package net.codejava.service.admin.adminProduct;

import net.codejava.dto.ProductDto;
import net.codejava.entity.Category;
import net.codejava.entity.Product;
import net.codejava.enums.OrderStatus;
import net.codejava.exceptions.ValidationException;
import net.codejava.repository.CartItemRepository;
import net.codejava.repository.CategoryRepository;
import net.codejava.repository.FAQRepository;
import net.codejava.repository.ProductRepository;
import net.codejava.repository.ReviewRepository;
import net.codejava.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminProductServiceImpl implements AdminProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final WishlistRepository wishlistRepository;
    private final FAQRepository faqRepository;
    private final ReviewRepository reviewRepository;
    private final CartItemRepository cartItemRepository;

    @Override
    public ProductDto addProduct(ProductDto productDto) throws IOException {

        Product product = new Product();

        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setImg(productDto.getImg().getBytes());

        Category category = categoryRepository
                .findById(productDto.getCategoryId())
                .orElseThrow();

        product.setCategory(category);

        return productRepository.save(product).getDto();
    }

    @Override
    public List<ProductDto> getAllProducts() {

        List<Product> products = productRepository.findAllByActiveTrue();

        return products.stream()
                .map(Product::getDto)
                .collect(Collectors.toList());
    }
    public List<ProductDto> getAllProductByName(String name) {

        List<Product> products = productRepository.findAllByNameContainingAndActiveTrue(name);

        return products.stream()
                .map(Product::getDto)
                .collect(Collectors.toList());
    }
    @Transactional
    public Boolean deleteProduct(Long id){

        if(productRepository.existsById(id)){
            if (hasHistoricalOrders(id)) {
                throw new ValidationException("Product cannot be deleted because it is part of existing orders.");
            }

            deleteProductRelations(id);
            productRepository.deleteById(id);
            return true;
        }

        return false;
    }

    @Override
    @Transactional
    public Boolean forceDeleteProduct(Long id) {
        Optional<Product> optionalProduct = productRepository.findById(id);
        if (optionalProduct.isEmpty()) {
            return false;
        }

        Product product = optionalProduct.get();
        deleteProductRelations(id);

        if (hasHistoricalOrders(id)) {
            product.setActive(false);
            productRepository.save(product);
        } else {
            productRepository.delete(product);
        }

        return true;
    }
    public ProductDto getProductById(Long productId){
        Optional<Product> optionalProduct = productRepository.findByIdAndActiveTrue(productId);
        if(optionalProduct.isPresent()){
            return optionalProduct.get().getDto();
        }else{
            return null;
        }
    }
    public ProductDto updateProduct(Long productId, ProductDto productDto) throws IOException {

        Optional<Product> optionalProduct = productRepository.findByIdAndActiveTrue(productId);
        Optional<Category> optionalCategory =
                categoryRepository.findById(productDto.getCategoryId());

        if(optionalProduct.isPresent() && optionalCategory.isPresent()){

            Product product = optionalProduct.get();

            product.setName(productDto.getName());
            product.setPrice(productDto.getPrice());
            product.setDescription(productDto.getDescription());
            product.setCategory(optionalCategory.get());

            if(productDto.getImg() != null){
                product.setImg(productDto.getImg().getBytes());
            }

            return productRepository.save(product).getDto();
        }

        return null;
    }

    private boolean hasHistoricalOrders(Long productId) {
        return cartItemRepository.existsByProduct_IdAndOrder_OrderStatusIn(
                productId,
                List.of(OrderStatus.Placed, OrderStatus.Shipped, OrderStatus.Delivered)
        );
    }

    private void deleteProductRelations(Long productId) {
        wishlistRepository.deleteAllByProduct_Id(productId);
        faqRepository.deleteAllByProduct_Id(productId);
        reviewRepository.deleteAllByProduct_Id(productId);
        cartItemRepository.deleteAllByProduct_IdAndOrder_OrderStatus(productId, OrderStatus.Pending);
    }


}
