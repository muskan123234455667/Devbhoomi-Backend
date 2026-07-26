package net.codejava.controller;

import net.codejava.dto.OrderDto;
import net.codejava.service.cart.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customer")
public class TrackingController {

    private final CartService cartService;

    @GetMapping("/order/{trackingId}")
    public ResponseEntity<OrderDto> searchOrderByTrackingId(@PathVariable UUID trackingId) {

        OrderDto orderDto = cartService.searchOrderByTrackingId(trackingId);

        if (orderDto == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(orderDto);
    }
}
