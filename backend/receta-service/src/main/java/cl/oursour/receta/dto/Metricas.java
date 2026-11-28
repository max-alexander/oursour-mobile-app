package cl.oursour.receta.dto;

import java.util.List;

// Respuesta de GET /api/recetas/metricas (top 5 de cada tipo)
public record Metricas(
		List<ConteoMetrica> ingredientes,
		List<ConteoMetrica> combinaciones,
		List<ConteoMetrica> recetas,
		List<ConteoMetrica> busquedas) {
}
