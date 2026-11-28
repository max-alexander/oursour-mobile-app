package cl.oursour.receta.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "recetas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Receta {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "El título es obligatorio")
	@Column(nullable = false, length = 100)
	private String titulo;

	@NotNull(message = "El tipo es obligatorio")
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private TipoReceta tipo;

	@NotBlank(message = "La descripción es obligatoria")
	@Column(nullable = false, length = 300)
	private String descripcion;

	// Ingredientes con su cantidad -> tabla receta_ingredientes
	@Valid
	@NotEmpty(message = "La receta debe tener al menos un ingrediente")
	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "receta_ingredientes", joinColumns = @JoinColumn(name = "receta_id"))
	private List<RecetaIngrediente> ingredientes = new ArrayList<>();

	// Pasos en orden -> tabla receta_pasos (la columna "orden" guarda la posición)
	@NotEmpty(message = "La receta debe tener al menos un paso")
	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "receta_pasos", joinColumns = @JoinColumn(name = "receta_id"))
	@OrderColumn(name = "orden")
	@Column(name = "paso", nullable = false, length = 300)
	private List<String> pasos = new ArrayList<>();

	@NotNull(message = "El producto asociado es obligatorio")
	@Column(name = "producto_id", nullable = false)
	private Long productoId;
}
