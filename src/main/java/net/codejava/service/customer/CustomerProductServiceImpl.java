package net.codejava.service.customer;

import net.codejava.dto.FAQDto;
import net.codejava.dto.ProductDetailDto;
import net.codejava.dto.ProductDto;
import net.codejava.dto.ReviewDto;
import net.codejava.entity.FAQ;
import net.codejava.entity.Product;
import net.codejava.entity.Review;
import net.codejava.repository.FAQRepository;
import net.codejava.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import net.codejava.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerProductServiceImpl implements CustomerProductService {


    private final ProductRepository productRepository;
    private final FAQRepository faqRepository;
    private final ReviewRepository reviewRepository;

    @Override
    public List<ProductDto> getAllProducts() {
        List<Product> products = productRepository.findAllByActiveTrue();
        return products.stream()
                .map(Product::getDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductDto> getAllProductByName(String name) {
        return searchProductByTitle(name);
    }

    @Override
    public List<ProductDto> searchProductByTitle(String name) {
        List<Product> products = productRepository.findAllByNameContainingAndActiveTrue(name);
        return products.stream()
                .map(Product::getDto)
                .collect(Collectors.toList());
    }
    public ProductDetailDto getProductDetailById(Long productId) {
        Optional<Product> optionalProduct = productRepository.findByIdAndActiveTrue(productId);

        if (optionalProduct.isEmpty()) {
            return null;
        }

        List<FAQ> faqList = faqRepository.findAllByProduct_Id(productId);
        List<Review> reviewList = reviewRepository.findAllByProduct_Id(productId);

        ProductDetailDto productDetailDto = new ProductDetailDto();
        productDetailDto.setProductDto(optionalProduct.get().getDto());

        List<FAQDto> faqDtoList = faqList.stream()
                .map(FAQ::getFAQDto)
                .collect(Collectors.toList());

        List<ReviewDto> reviewDtoList = reviewList.stream()
                .map(Review::getDto)
                .collect(Collectors.toList());

        productDetailDto.setFaqDtoList(faqDtoList);
        productDetailDto.setReviewDtoList(reviewDtoList);


        return productDetailDto;
    }

    public List<ProductDto> getRecommendedProducts(Long productId) {

        Optional<Product> optionalProduct = productRepository.findByIdAndActiveTrue(productId);

        if (optionalProduct.isEmpty()) {
            return List.of();
        }

        Product currentProduct = optionalProduct.get();

        if (currentProduct.getCategory() == null) {
            return List.of();
        }

        Long categoryId = currentProduct.getCategory().getId();

        List<Product> recommendedProducts =
                productRepository.findTop4ByCategory_IdAndIdNotAndActiveTrue(categoryId, productId);

        return recommendedProducts.stream()
                .map(Product::getDto)
                .collect(Collectors.toList());
    }
}
