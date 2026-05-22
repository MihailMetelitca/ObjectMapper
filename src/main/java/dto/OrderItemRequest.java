package dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO for {@link entity.OrderItem}
 */
public record OrderItemRequest( @NotNull(message = "ID продукта обязателен") @NotNull
                                Long productId,
                               @NotNull(message = "Количество обязательно")
                               @Positive(message = "Количество должно быть положительным")
                               Integer quantity) {
}