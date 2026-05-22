package dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * DTO for {@link entity.Product}
 */
public record ProductRequest(@NotBlank(message = "Название продукта обязательно") String name, String description,
                             @NotNull(message = "Цена обязательна") @Positive(message = "Цена должна быть положительной") BigDecimal price,
                             @NotNull(message = "Количество на складе обязательно") @PositiveOrZero(message = "Количество не может быть отрицательным") Integer quantityInStock) {
}