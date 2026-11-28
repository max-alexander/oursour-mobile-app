package cl.oursour.pedido.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemRequest(
		@NotNull Long productoId,
		@NotNull @Min(value = 1, message = "La cantidad debe ser al menos 1") Integer cantidad) {
}
