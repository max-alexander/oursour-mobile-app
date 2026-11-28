package cl.oursour.receta.dto;

import java.util.List;

// Respuesta de GET /api/recetas/metricas
// ingredientes y combinaciones vienen con ids ("1" o "1,10,62"); la app los cambia por nombres
public record Metricas(
		long totalBusquedas,
		List<ConteoMetrica> busquedasPorDia, // últimos 7 días, valor = "2026-11-28"
		List<ConteoMetrica> ingredientes,    // top 5
		List<ConteoMetrica> combinaciones,   // top 5
		List<ConteoMetrica> recetas) {       // top 5
}
