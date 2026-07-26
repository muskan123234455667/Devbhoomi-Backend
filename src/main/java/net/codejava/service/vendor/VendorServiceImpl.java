package net.codejava.service.vendor;

import lombok.RequiredArgsConstructor;
import net.codejava.dto.*;
import net.codejava.entity.*;
import net.codejava.enums.OrderStatus;
import net.codejava.enums.VendorStatus;
import net.codejava.exceptions.ValidationException;
import net.codejava.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VendorServiceImpl implements VendorService {

    private final VendorRepository vendorRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;
    private final CouponRepository couponRepository;
    private final WishlistRepository wishlistRepository;
    private final FAQRepository faqRepository;
    private final ReviewRepository reviewRepository;
    private final CartItemRepository cartItemRepository;

    // ===================== VENDOR REGISTRATION & PROFILE =====================

    @Override
    public VendorDto registerVendor(Long userId, VendorRegisterRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (vendorRepository.existsByUser(user)) {
            throw new IllegalStateException("Vendor profile already exists for this user");
        }
        Vendor vendor = Vendor.builder()
                .user(user)
                .businessName(request.getBusinessName())
                .phone(request.getPhone())
                .address(request.getAddress())
                .gstin(request.getGstin())
                .status(VendorStatus.PENDING)
                .build();
        return toDto(vendorRepository.save(vendor));
    }

    @Override
    public VendorDto getVendorProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Vendor vendor = vendorRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Vendor profile not found"));
        return toDto(vendor);
    }

    @Override
    public VendorDto updateVendorProfile(Long userId, VendorRegisterRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Vendor vendor = vendorRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Vendor profile not found"));
        vendor.setBusinessName(request.getBusinessName());
        vendor.setPhone(request.getPhone());
        vendor.setAddress(request.getAddress());
        vendor.setGstin(request.getGstin());
        return toDto(vendorRepository.save(vendor));
    }

    // ===================== PRODUCTS =====================

    @Override
    public ProductDto addProduct(Long userId, ProductDto dto) throws IOException {
        Vendor vendor = getApprovedVendor(userId);
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        Product product = new Product();
        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setDescription(dto.getDescription());
        product.setCategory(category);
        product.setVendor(vendor);  // ← link to vendor
        if (dto.getImg() != null) {
            product.setImg(dto.getImg().getBytes());
        }
        return productRepository.save(product).getDto();
    }

    @Override
    public ProductDto updateProduct(Long userId, Long productId, ProductDto dto) throws IOException {
        getApprovedVendor(userId);
        Product product = productRepository.findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setDescription(dto.getDescription());
        product.setCategory(category);
        if (dto.getImg() != null) {
            product.setImg(dto.getImg().getBytes());
        }
        return productRepository.save(product).getDto();
    }

    @Override
    @Transactional
    public boolean deleteProduct(Long userId, Long productId) {
        getApprovedVendor(userId);
        if (productRepository.existsById(productId)) {
            if (hasHistoricalOrders(productId)) {
                throw new ValidationException("Product cannot be deleted because it is part of existing orders.");
            }

            deleteProductRelations(productId);
            productRepository.deleteById(productId);
            return true;
        }
        return false;
    }

    @Override
    @Transactional
    public boolean forceDeleteProduct(Long userId, Long productId) {
        getApprovedVendor(userId);
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (optionalProduct.isEmpty()) {
            return false;
        }

        Product product = optionalProduct.get();
        deleteProductRelations(productId);

        if (hasHistoricalOrders(productId)) {
            product.setActive(false);
            productRepository.save(product);
        } else {
            productRepository.delete(product);
        }
        return true;
    }

    @Override
    public List<ProductDto> getMyProducts(Long userId) {
        Vendor vendor = getApprovedVendor(userId);
        return productRepository.findAllByVendorAndActiveTrue(vendor).stream()
                .map(Product::getDto)
                .collect(Collectors.toList());
    }

    // ===================== ORDERS =====================

    @Override
    public List<OrderDto> getVendorOrders(Long userId) {
        Vendor vendor = getApprovedVendor(userId);
        List<Product> myProducts = productRepository.findAllByVendorAndActiveTrue(vendor);
        if (myProducts.isEmpty()) return Collections.emptyList();

        Set<Long> myProductIds = myProducts.stream()
                .map(Product::getId).collect(Collectors.toSet());

        // Get all placed/shipped/delivered orders
        List<Order> allOrders = orderRepository.findAllByOrderStatusIn(
                List.of(OrderStatus.Placed, OrderStatus.Shipped, OrderStatus.Delivered));

        // Filter to orders that contain at least one of vendor's products
        return allOrders.stream()
                .filter(order -> order.getCartItems().stream()
                        .anyMatch(ci -> myProductIds.contains(ci.getProduct().getId())))
                .map(Order::getOrderDto)
                .collect(Collectors.toList());
    }

    @Override
    public void updateOrderStatus(Long userId, Long orderId, String status) {
        getApprovedVendor(userId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        try {
            order.setOrderStatus(OrderStatus.valueOf(status));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }
        orderRepository.save(order);
    }

    // ===================== COUPONS =====================

    @Override
    public List<CouponDto> getVendorCoupons(Long userId) {
        Vendor vendor = getApprovedVendor(userId);
        return couponRepository.findAllByVendor(vendor).stream()
                .map(this::couponToDto)
                .collect(Collectors.toList());
    }

    @Override
    public CouponDto addVendorCoupon(Long userId, CouponDto dto) {
        Vendor vendor = getApprovedVendor(userId);
        if (couponRepository.existsByCode(dto.getCode())) {
            throw new IllegalStateException("Coupon code already exists");
        }
        Coupon coupon = new Coupon();
        coupon.setName(dto.getName());
        coupon.setCode(dto.getCode().toUpperCase());
        coupon.setDiscount(dto.getDiscount());
        coupon.setExpirationDate(dto.getExpirationDate());
        coupon.setVendor(vendor);
        return couponToDto(couponRepository.save(coupon));
    }

    // ===================== ANALYTICS =====================

    @Override
    public AnalyticsResponse getVendorAnalytics(Long userId) {
        Vendor vendor = getApprovedVendor(userId);
        List<Product> myProducts = productRepository.findAllByVendorAndActiveTrue(vendor);

        if (myProducts.isEmpty()) {
            return new AnalyticsResponse(0L, 0L, 0L, 0L, 0L, 0L, 0L, Collections.emptyList());
        }

        Set<Long> myProductIds = myProducts.stream()
                .map(Product::getId).collect(Collectors.toSet());

        // Date ranges
        LocalDate now = LocalDate.now();
        Date currentMonthStart = toDate(now.withDayOfMonth(1));
        Date currentMonthEnd   = toDate(now.withDayOfMonth(now.lengthOfMonth()));
        Date prevMonthStart    = toDate(now.minusMonths(1).withDayOfMonth(1));
        Date prevMonthEnd      = toDate(now.minusMonths(1).withDayOfMonth(
                now.minusMonths(1).lengthOfMonth()));

        // Placed orders only (confirmed)
        List<Order> currentMonthOrders = orderRepository
                .findByDateBetweenAndOrderStatus(currentMonthStart, currentMonthEnd, OrderStatus.Placed);
        List<Order> prevMonthOrders = orderRepository
                .findByDateBetweenAndOrderStatus(prevMonthStart, prevMonthEnd, OrderStatus.Placed);

        // Filter to vendor's orders
        List<Order> myCurrentOrders = currentMonthOrders.stream()
                .filter(o -> o.getCartItems().stream()
                        .anyMatch(ci -> myProductIds.contains(ci.getProduct().getId())))
                .collect(Collectors.toList());

        List<Order> myPrevOrders = prevMonthOrders.stream()
                .filter(o -> o.getCartItems().stream()
                        .anyMatch(ci -> myProductIds.contains(ci.getProduct().getId())))
                .collect(Collectors.toList());

        // Earnings: sum of cartItem prices * qty for vendor's products
        long currentEarnings = calcEarnings(myCurrentOrders, myProductIds);
        long prevEarnings     = calcEarnings(myPrevOrders, myProductIds);

        // All orders (any status) for status breakdown
        List<Order> allOrders = orderRepository.findAllByOrderStatusIn(
                List.of(OrderStatus.Placed, OrderStatus.Shipped, OrderStatus.Delivered));
        List<Order> myAllOrders = allOrders.stream()
                .filter(o -> o.getCartItems().stream()
                        .anyMatch(ci -> myProductIds.contains(ci.getProduct().getId())))
                .collect(Collectors.toList());

        // Status breakdown
        Map<String, Long> statusCount = myAllOrders.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getOrderStatus().name(), Collectors.counting()));

        List<Map<String, Object>> statusList = statusCount.entrySet().stream()
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("orderStatus", e.getKey());
                    m.put("count", e.getValue());
                    return m;
                }).collect(Collectors.toList());

        long placed    = statusCount.getOrDefault("Placed", 0L);
        long shipped   = statusCount.getOrDefault("Shipped", 0L);
        long delivered = statusCount.getOrDefault("Delivered", 0L);

        return new AnalyticsResponse(
                placed, shipped, delivered,
                (long) myCurrentOrders.size(),
                (long) myPrevOrders.size(),
                currentEarnings,
                prevEarnings,
                statusList);
    }

    // ===================== HELPERS =====================

    private long calcEarnings(List<Order> orders, Set<Long> productIds) {
        return orders.stream().flatMap(o -> o.getCartItems().stream())
                .filter(ci -> productIds.contains(ci.getProduct().getId()))
                .mapToLong(ci -> (ci.getPrice() != null ? ci.getPrice() : 0L)
                        * (ci.getQuantity() != null ? ci.getQuantity() : 1L))
                .sum();
    }

    private Date toDate(LocalDate ld) {
        return Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());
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

    private Vendor getApprovedVendor(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Vendor vendor = vendorRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Vendor profile not found"));
        if (vendor.getStatus() != VendorStatus.APPROVED) {
            throw new IllegalStateException("Vendor is not approved yet");
        }
        return vendor;
    }

    private VendorDto toDto(Vendor vendor) {
        VendorDto dto = new VendorDto();
        dto.setId(vendor.getId());
        dto.setUserId(vendor.getUser().getId());
        dto.setUserEmail(vendor.getUser().getEmail());
        dto.setBusinessName(vendor.getBusinessName());
        dto.setPhone(vendor.getPhone());
        dto.setAddress(vendor.getAddress());
        dto.setGstin(vendor.getGstin());
        dto.setStatus(vendor.getStatus());
        dto.setCreatedAt(vendor.getCreatedAt());
        dto.setApprovedAt(vendor.getApprovedAt());
        return dto;
    }

    private CouponDto couponToDto(Coupon c) {
        CouponDto dto = new CouponDto();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setCode(c.getCode());
        dto.setDiscount(c.getDiscount());
        dto.setExpirationDate(c.getExpirationDate());
        return dto;
    }
}
