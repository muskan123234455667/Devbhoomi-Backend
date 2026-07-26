package net.codejava.service.admin.adminorder;

import net.codejava.dto.AnalyticsResponse;
import net.codejava.dto.OrderDto;

import java.util.List;

public interface AdminOrderService {

    List<OrderDto> getAllPlacedOrders();
    OrderDto changeOrderStatus(Long orderId, String status);
    AnalyticsResponse calculateAnalytics();

}