package cl.oursour.receta.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import cl.oursour.receta.dto.ConteoMetrica;
import cl.oursour.receta.dto.Metricas;
import cl.oursour.receta.model.Evento;
import cl.oursour.receta.repository.EventoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MetricaService {

	private static final int TOP = 5;

	private final EventoRepository eventoRepository;

	public Metricas obtener() {
		return new Metricas(
				eventoRepository.countByTipo(Evento.BUSQUEDA),
				busquedasPorDia(),
				top(Evento.INGREDIENTE),
				top(Evento.COMBINACION),
				top(Evento.RECETA));
	}

	public void reiniciar() {
		eventoRepository.deleteAll();
	}

	private List<ConteoMetrica> top(String tipo) {
		return eventoRepository.contarPorTipo(tipo, PageRequest.of(0, TOP));
	}

	// Tendencia: cuántas búsquedas hubo cada uno de los últimos 7 días (de más antiguo a hoy)
	private List<ConteoMetrica> busquedasPorDia() {
		LocalDate hoy = LocalDate.now();
		List<Evento> eventos = eventoRepository.findByTipoAndFechaAfter(Evento.BUSQUEDA,
				hoy.minusDays(6).atStartOfDay());

		List<ConteoMetrica> resultado = new ArrayList<>();
		for (int diasAtras = 6; diasAtras >= 0; diasAtras--) {
			LocalDate dia = hoy.minusDays(diasAtras);
			long cantidad = eventos.stream().filter(e -> e.getFecha().toLocalDate().equals(dia)).count();
			resultado.add(new ConteoMetrica(dia.toString(), cantidad));
		}
		return resultado;
	}
}
