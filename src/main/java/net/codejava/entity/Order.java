package net.codejava.entity;

import net.codejava.dto.OrderDto;
import net.codejava.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderDescription;

    @Temporal(TemporalType.TIMESTAMP)
    private Date date;

    // amount can be same as totalAmount; keep one if you want
    private Long amount;

    private String address;

    private String payment; // COD / ONLINE etc.

    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus = OrderStatus.Pending;

    private Long totalAmount;

    private Long discount;

    @Column(unique = true)
    private UUID trackingId;

    // User mapping (assumes User entity exists)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;
    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "coupon_id", referencedColumnName = "id")
    private Coupon coupon;

    // CartItems mapping
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> cartItems = new ArrayList<>();

    public OrderDto getOrderDto(){

        OrderDto orderDto = new OrderDto();

        orderDto.setId(id);
        orderDto.setOrderDescription(orderDescription);
        orderDto.setAddress(address);
        orderDto.setTrackingId(trackingId);
        orderDto.setAmount(amount);
        orderDto.setDate(date);
        orderDto.setOrderStatus(orderStatus);
        orderDto.setUserName(user.getUsername());

        if(coupon != null){
            orderDto.setCouponName(coupon.getName());
        }

        return orderDto;
    }
}