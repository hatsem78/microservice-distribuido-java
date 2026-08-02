package product_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ProductRequest(
        String id,

        @NotBlank(message="El nombre del producto no debe estar vacío")
        String name,

        String description,

        @NotNull(message="El precio es requerido")
        @Positive(message = "El precio debe ser mayor a cero")
        BigDecimal price
) {

}
