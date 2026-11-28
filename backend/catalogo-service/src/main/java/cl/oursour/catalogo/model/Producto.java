package cl.oursour.catalogo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Producto Our Sour que se vende en la app
@Entity
@Table(name = "productos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "El nombre es obligatorio")
	@Column(nullable = false, length = 100)
	private String nombre;

	@NotBlank(message = "La descripción es obligatoria")
	@Column(nullable = false, length = 500)
	private String descripcion;

	@NotNull(message = "El precio es obligatorio")
	@Min(value = 1, message = "El precio debe ser mayor a 0")
	@Column(nullable = false)
	private Integer precio;

	@NotNull(message = "El stock es obligatorio")
	@Min(value = 0, message = "El stock no puede ser negativo")
	@Column(nullable = false)
	private Integer stock;

	// Ingrediente de la despensa que representa este producto (ej: "Our Sour Limón")
	@NotNull(message = "El ingrediente asociado es obligatorio")
	@Column(name = "ingrediente_id", nullable = false)
	private Long ingredienteId;
}
