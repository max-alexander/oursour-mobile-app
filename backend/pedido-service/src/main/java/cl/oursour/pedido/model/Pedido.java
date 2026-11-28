package cl.oursour.pedido.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pedidos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pedido {

	public static final String SOLICITADO = "Solicitado";
	public static final String EN_PREPARACION = "En preparación";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "usuario_email", nullable = false, length = 150)
	private String usuarioEmail;

	@Column(nullable = false)
	private LocalDateTime fecha;

	@Column(name = "tipo_entrega", nullable = false, length = 30)
	private String tipoEntrega;

	@Column(nullable = false, length = 300)
	private String direccion;

	@Column(nullable = false)
	private Integer subtotal;

	@Column(nullable = false)
	private Integer despacho;

	@Column(nullable = false)
	private Integer total;

	@Column(nullable = false, length = 30)
	private String estado;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "pedido_items", joinColumns = @JoinColumn(name = "pedido_id"))
	private List<PedidoItem> items = new ArrayList<>();
}
