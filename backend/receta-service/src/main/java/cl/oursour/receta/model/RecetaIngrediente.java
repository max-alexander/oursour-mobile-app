package cl.oursour.receta.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// @Embeddable: no es una tabla propia, son filas de "receta_ingredientes" que pertenecen a una receta
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecetaIngrediente {

	@NotNull
	@Column(name = "ingrediente_id", nullable = false)
	private Long ingredienteId;

	@NotBlank(message = "La cantidad es obligatoria")
	@Column(nullable = false, length = 50)
	private String cantidad;
}
