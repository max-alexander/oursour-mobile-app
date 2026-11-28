package cl.oursour.receta.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import cl.oursour.receta.dto.RecetaRecomendada;
import cl.oursour.receta.model.Evento;
import cl.oursour.receta.model.Receta;
import cl.oursour.receta.model.RecetaIngrediente;
import cl.oursour.receta.repository.EventoRepository;
import cl.oursour.receta.repository.RecetaRepository;
import lombok.RequiredArgsConstructor;

// Motor de sugerencia de recetas: la funcionalidad principal del proyecto
@Service
@RequiredArgsConstructor
public class MotorRecomendacion {

	private final RecetaRepository recetaRepository;
	private final EventoRepository eventoRepository;

	public List<RecetaRecomendada> recomendar(List<Long> ingredientes) {
		Set<Long> seleccionados = new TreeSet<>(ingredientes); // TreeSet: sin repetidos y ordenado
		registrarBusqueda(seleccionados);
		return calcular(recetaRepository.findAll(), seleccionados);
	}

	// Compara los ingredientes seleccionados con los de cada receta y calcula el % de coincidencia.
	// Solo devuelve recetas con al menos un ingrediente en común (o todas si no se seleccionó nada).
	public List<RecetaRecomendada> calcular(List<Receta> recetas, Set<Long> seleccionados) {
		List<RecetaRecomendada> resultado = new ArrayList<>();

		for (Receta receta : recetas) {
			List<Long> idsReceta = receta.getIngredientes().stream()
					.map(RecetaIngrediente::getIngredienteId)
					.toList();
			long coincidencias = idsReceta.stream().filter(seleccionados::contains).count();

			if (seleccionados.isEmpty() || coincidencias > 0) {
				int porcentaje = idsReceta.isEmpty() ? 0 : (int) (coincidencias * 100 / idsReceta.size());
				List<Long> faltantes = idsReceta.stream().filter(id -> !seleccionados.contains(id)).toList();
				resultado.add(new RecetaRecomendada(receta, porcentaje, faltantes));
			}
		}

		// Primero las recetas con mayor coincidencia
		resultado.sort(Comparator.comparingInt(RecetaRecomendada::porcentaje).reversed());
		return resultado;
	}

	// Guarda cada ingrediente y la combinación completa (ej: "1,10,62") para las métricas
	private void registrarBusqueda(Set<Long> seleccionados) {
		if (seleccionados.isEmpty()) {
			return;
		}
		// Una búsqueda (el valor es cuántos ingredientes se marcaron)
		eventoRepository.save(new Evento(Evento.BUSQUEDA, String.valueOf(seleccionados.size())));
		for (Long id : seleccionados) {
			eventoRepository.save(new Evento(Evento.INGREDIENTE, id.toString()));
		}
		if (seleccionados.size() > 1) {
			String combinacion = seleccionados.stream().map(String::valueOf).collect(Collectors.joining(","));
			eventoRepository.save(new Evento(Evento.COMBINACION, combinacion));
		}
	}
}
