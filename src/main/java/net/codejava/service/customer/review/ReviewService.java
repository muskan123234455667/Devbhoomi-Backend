package net.codejava.service.customer.review;

import net.codejava.dto.OrderedProductsResponseDto;
import net.codejava.dto.ReviewDto;

import java.io.IOException;

public interface ReviewService {
    OrderedProductsResponseDto getOrderedProductsDetailsByOrderId(Long orderId);
    ReviewDto giveReview(ReviewDto reviewDto) throws IOException;
}