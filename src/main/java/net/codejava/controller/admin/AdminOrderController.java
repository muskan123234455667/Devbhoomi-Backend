package net.codejava.controller.admin;

import net.codejava.dto.AnalyticsResponse;
import net.codejava.dto.OrderDto;
import net.codejava.service.admin.adminorder.AdminOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminOrderController {

    private final AdminOrderService adminOrderService;


    @GetMapping({"/placedOrders", "/placeorders"})
    public ResponseEntity<List<OrderDto>> getAllPlacedOrders(){

        return ResponseEntity.ok(adminOrderService.getAllPlacedOrders());

    }
    @PutMapping("/order/{orderId}/{status}")
    public ResponseEntity<?> changeOrderStatus(
            @PathVariable Long orderId,
            @PathVariable String status){

        OrderDto orderDto =
                adminOrderService.changeOrderStatus(orderId, status);

        if(orderDto == null){
            return ResponseEntity.badRequest().body("Order not found");
        }

        return ResponseEntity.ok(orderDto);
    }
    @GetMapping("/order/analytics")
    public ResponseEntity<AnalyticsResponse> getAnalytics() {
        return ResponseEntity.ok(adminOrderService.calculateAnalytics());
    }

}
