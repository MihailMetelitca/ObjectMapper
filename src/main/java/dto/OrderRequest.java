package dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO for {@link entity.Order}
 */
public record OrderRequest(@NotNull(message = "ID покупателя обязателен")
                           Long customerId,
                           @NotNull @NotBlank(message = "Адрес доставки обязателен")
                           String shippingAddress,
                           @NotNull @Valid
                           List<OrderItemResponse> orderItems) {
}