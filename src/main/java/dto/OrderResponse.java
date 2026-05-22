package dto;

import entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id,
                           CustomerResponse customer,
                           List<OrderItemResponse> items,
                           LocalDateTime orderDate,
                           String shippingAddress,
                           BigDecimal totalPrice,
                           OrderStatus orderStatus) {
}