package cl.oursour.receta.dto;

import java.util.List;

import cl.oursour.receta.model.Receta;

// Resultado del motor: la receta, el % de coincidencia y los ids de los ingredientes que faltan
public record RecetaRecomendada(Receta receta, int porcentaje, List<Long> faltantes) {
}
