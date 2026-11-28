package cl.oursour.receta.service;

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

	public void registrarBusqueda(String texto) {
		eventoRepository.save(new Evento(Evento.BUSQUEDA, texto.trim().toLowerCase()));
	}

	public Metricas obtener() {
		return new Metricas(
				top(Evento.INGREDIENTE),
				top(Evento.COMBINACION),
				top(Evento.RECETA),
				top(Evento.BUSQUEDA));
	}

	private List<ConteoMetrica> top(String tipo) {
		return eventoRepository.contarPorTipo(tipo, PageRequest.of(0, TOP));
	}
}
