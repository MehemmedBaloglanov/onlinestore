package az.onlinestore.product;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateProductRequest(

        @NotBlank
        @Size(max = 75)
        String name,

        @Size(max = 1000)
        String description,

        @NotNull
        @Digits(integer = 8, fraction = 2)
        @Positive
        BigDecimal price,

        @NotNull
        Long categoryId
) {
}
