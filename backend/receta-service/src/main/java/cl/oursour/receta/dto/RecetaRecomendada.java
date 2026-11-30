package cl.oursour.receta.dto;

import java.util.List;

import cl.oursour.receta.model.Receta;

public record RecetaRecomendada(Receta receta, int porcentaje, List<Long> faltantes) {
}
