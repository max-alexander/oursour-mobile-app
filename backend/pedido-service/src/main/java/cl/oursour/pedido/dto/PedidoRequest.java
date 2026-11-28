package cl.oursour.pedido.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

// Lo que envía la app al confirmar el pago. El precio NO viene de la app: se consulta al catálogo.
public record PedidoRequest(
		@Valid @NotEmpty(message = "El carro está vacío") List<ItemRequest> items,
		boolean retiroEnTienda,
		@NotBlank(message = "La dirección es obligatoria") String direccion) {
}
