package net.codejava.controller.customer;

import com.fasterxml.jackson.databind.JsonNode;
import net.codejava.dto.AddProductInCartDto;
import net.codejava.dto.OrderDto;
import net.codejava.dto.PlaceOrderDto;
import net.codejava.entity.User;
import net.codejava.exceptions.ValidationException;
import net.codejava.repository.UserRepository;
import net.codejava.service.cart.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;

    @PostMapping("/cart")
    public ResponseEntity<?> addProductToCart(@RequestBody JsonNode payload) {
        try {
            Long productId = extractId(payload, "productId");
            if (productId == null) {
                productId = extractId(payload, "product");
            }
            if (productId == null) {
                productId = extractId(payload, "id");
            }

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
            }

            User user = userRepository.findFirstByEmail(authentication.getName()).orElse(null);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Authenticated user not found");
            }

            Long userId = user.getId();

            if (userId == null || productId == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Invalid payload. userId: " + userId + ", productId: " + productId);
            }

            AddProductInCartDto addProductInCartDto = new AddProductInCartDto();
            addProductInCartDto.setUserId(userId);
            addProductInCartDto.setProductId(productId);

            return cartService.addProductToCart(addProductInCartDto);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }

    }
    @GetMapping("/cart/{userId}")
    public ResponseEntity<?> getCartByUserId(@PathVariable Long userId) {
        OrderDto orderDto = cartService.getCartByUserId(userId);
        return ResponseEntity.status(HttpStatus.OK).body(orderDto);
    }

    private Long extractId(JsonNode payload, String fieldName) {
        JsonNode node = payload.get(fieldName);
        if (node == null || node.isNull()) {
            return null;
        }

        if (node.isIntegralNumber()) {
            return node.longValue();
        }

        if (node.isTextual()) {
            try {
                return Long.parseLong(node.asText());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }

        if (node.isObject()) {
            JsonNode idNode = node.get("id");
            if (idNode != null && idNode.isIntegralNumber()) {
                return idNode.longValue();
            }
            if (idNode != null && idNode.isTextual()) {
                try {
                    return Long.parseLong(idNode.asText());
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
        }

        return null;
    }

    @GetMapping("/coupon/{userId}/{code}")
    public ResponseEntity<?> applyCoupon(@PathVariable Long userId, @PathVariable String code) {

        try {

            OrderDto orderDto = cartService.applyCoupon(userId, code);
            return ResponseEntity.ok(orderDto);

        } catch (ValidationException ex) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());

        }

    }
    @PostMapping("/addition")
    public ResponseEntity<OrderDto> increaseProductQuantity(
            @RequestBody AddProductInCartDto addProductInCartDto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cartService.increaseProductQuantity(addProductInCartDto));
    }
    @PostMapping("/deduction")
    public ResponseEntity<OrderDto> decreaseProductQuantity(
            @RequestBody AddProductInCartDto addProductInCartDto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cartService.decreaseProductQuantity(addProductInCartDto));
    }
    @PostMapping("/place-order")
    public ResponseEntity<OrderDto> placeOrder(
            @RequestBody PlaceOrderDto placeOrderDto){

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cartService.placeOrder(placeOrderDto));
    }
    @GetMapping("/myOrders/{userId}")
    public ResponseEntity<List<OrderDto>> getMyPlacedOrders(
            @PathVariable Long userId){

        return ResponseEntity.ok(cartService.getMyPlacedOrders(userId));
    }
}
