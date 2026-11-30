package cl.oursour.receta.dto;

import java.util.List;

public record Metricas(
		long totalBusquedas,
		List<ConteoMetrica> busquedasPorDia, // últimos 7 días
		List<ConteoMetrica> ingredientes,
		List<ConteoMetrica> combinaciones,
		List<ConteoMetrica> recetas) {
}
