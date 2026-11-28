package cl.oursour.receta.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Cada búsqueda o consulta queda registrada; las métricas se calculan con GROUP BY sobre esta tabla
@Entity
@Table(name = "eventos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Evento {

	public static final String INGREDIENTE = "INGREDIENTE";
	public static final String COMBINACION = "COMBINACION";
	public static final String RECETA = "RECETA";
	public static final String BUSQUEDA = "BUSQUEDA";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 20)
	private String tipo;

	@Column(nullable = false, length = 200)
	private String valor;

	@Column(nullable = false)
	private LocalDateTime fecha;

	public Evento(String tipo, String valor) {
		this(null, tipo, valor, LocalDateTime.now());
	}
}
