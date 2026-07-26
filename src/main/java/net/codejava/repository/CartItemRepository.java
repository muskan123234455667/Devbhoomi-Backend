package net.codejava.repository;

import net.codejava.entity.CartItem;
import net.codejava.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByProduct_IdAndOrder_IdAndUser_Id(
            Long productId,
            Long orderId,
            Long userId
    );

    boolean existsByProduct_IdAndOrder_OrderStatusIn(Long productId, Collection<OrderStatus> orderStatuses);

    void deleteAllByProduct_IdAndOrder_OrderStatus(Long productId, OrderStatus orderStatus);
}
