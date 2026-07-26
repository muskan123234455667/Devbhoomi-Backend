package net.codejava.service.vendor;

import net.codejava.dto.*;
import java.io.IOException;
import java.util.List;

public interface VendorService {
    VendorDto registerVendor(Long userId, VendorRegisterRequest request);
    VendorDto getVendorProfile(Long userId);
    VendorDto updateVendorProfile(Long userId, VendorRegisterRequest request);

    // Products
    ProductDto addProduct(Long userId, ProductDto dto) throws IOException;
    ProductDto updateProduct(Long userId, Long productId, ProductDto dto) throws IOException;
    boolean deleteProduct(Long userId, Long productId);
    boolean forceDeleteProduct(Long userId, Long productId);
    List<ProductDto> getMyProducts(Long userId);

    // Orders
    List<OrderDto> getVendorOrders(Long userId);
    void updateOrderStatus(Long userId, Long orderId, String status);

    // Coupons
    List<CouponDto> getVendorCoupons(Long userId);
    CouponDto addVendorCoupon(Long userId, CouponDto dto);

    // Analytics
    AnalyticsResponse getVendorAnalytics(Long userId);
}
