package dto;

import entity.OrderItem;

import java.math.BigDecimal;

/**
 * DTO for {@link OrderItem}
 */
public record OrderItemResponse( Long productId,
                                 String productName,
                                 Integer quantity,
                                 BigDecimal priceAtOrder) {
}