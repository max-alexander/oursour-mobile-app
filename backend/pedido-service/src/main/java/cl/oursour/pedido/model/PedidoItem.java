package cl.oursour.pedido.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Filas de la tabla pedido_items que pertenecen a un pedido
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoItem {

	@Column(name = "producto_id", nullable = false)
	private Long productoId;

	@Column(nullable = false, length = 100)
	private String nombre;

	@Column(nullable = false)
	private Integer precio;

	@Column(nullable = false)
	private Integer cantidad;
}
