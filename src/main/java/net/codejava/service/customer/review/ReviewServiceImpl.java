package net.codejava.service.customer.review;

import net.codejava.dto.OrderedProductsResponseDto;
import net.codejava.dto.ProductDto;
import net.codejava.dto.ReviewDto;
import net.codejava.entity.*;
import net.codejava.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import net.codejava.repository.ProductRepository;
import net.codejava.repository.ReviewRepository;
import net.codejava.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final OrderRepository orderRepository;

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;

    @Override
    public OrderedProductsResponseDto getOrderedProductsDetailsByOrderId(Long orderId) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        OrderedProductsResponseDto orderedProductsResponseDto = new OrderedProductsResponseDto();

        if (optionalOrder.isPresent()) {
            orderedProductsResponseDto.setOrderAmount(optionalOrder.get().getAmount());

            List<ProductDto> productDtoList = new ArrayList<>();

            for (CartItem cartItems : optionalOrder.get().getCartItems()) {
                ProductDto productDto = new ProductDto();

                productDto.setId(cartItems.getProduct().getId());
                productDto.setName(cartItems.getProduct().getName());
                productDto.setPrice(Double.valueOf(cartItems.getPrice()));
                productDto.setQuantity(cartItems.getQuantity());
                productDto.setByteImg(cartItems.getProduct().getImg());

                productDtoList.add(productDto);
            }

            orderedProductsResponseDto.setProductDtoList(productDtoList);
        }

        return orderedProductsResponseDto;
    }
    public ReviewDto giveReview(ReviewDto reviewDto) throws IOException {

        Optional<Product> optionalProduct = productRepository.findById(reviewDto.getProductId());
        Optional<User> optionalUser = userRepository.findById(reviewDto.getUserId());

        if (optionalProduct.isEmpty() || optionalUser.isEmpty()) {
            return null;
        }

        Review review = new Review();
        review.setRating(reviewDto.getRating());
        review.setDescription(reviewDto.getDescription());
        review.setProduct(optionalProduct.get());
        review.setUser(optionalUser.get());

        if (reviewDto.getImg() != null && !reviewDto.getImg().isEmpty()) {
            review.setImg(reviewDto.getImg().getBytes());
        }

        Review savedReview = reviewRepository.save(review);
        return savedReview.getDto();
    }
}