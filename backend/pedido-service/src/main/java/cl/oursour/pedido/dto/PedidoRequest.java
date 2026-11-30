package cl.oursour.pedido.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

// el precio no viene de la app, se saca del catálogo
public record PedidoRequest(
		@Valid @NotEmpty(message = "El carro está vacío") List<ItemRequest> items,
		boolean retiroEnTienda,
		@NotBlank(message = "La dirección es obligatoria") String direccion) {
}
