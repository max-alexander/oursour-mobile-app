package cl.oursour.receta.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import cl.oursour.receta.exception.NegocioException;
import cl.oursour.receta.model.Evento;
import cl.oursour.receta.model.Receta;
import cl.oursour.receta.repository.EventoRepository;
import cl.oursour.receta.repository.RecetaRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecetaService {

	private final RecetaRepository recetaRepository;
	private final EventoRepository eventoRepository;

	public List<Receta> listar() {
		return recetaRepository.findAllByOrderByIdAsc();
	}

	public Receta buscar(Long id) {
		return recetaRepository.findById(id)
				.orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Receta no encontrada"));
	}

	// Ver el detalle cuenta como "receta consultada" para las métricas
	public Receta verDetalle(Long id) {
		Receta receta = buscar(id);
		eventoRepository.save(new Evento(Evento.RECETA, receta.getTitulo()));
		return receta;
	}

	public Receta crear(Receta receta) {
		receta.setId(null);
		return recetaRepository.save(receta);
	}

	public Receta actualizar(Long id, Receta datos) {
		Receta receta = buscar(id);
		receta.setTitulo(datos.getTitulo());
		receta.setTipo(datos.getTipo());
		receta.setDescripcion(datos.getDescripcion());
		receta.setProductoId(datos.getProductoId());
		// clear + addAll para que JPA reemplace las filas de las tablas hijas
		receta.getIngredientes().clear();
		receta.getIngredientes().addAll(datos.getIngredientes());
		receta.getPasos().clear();
		receta.getPasos().addAll(datos.getPasos());
		return recetaRepository.save(receta);
	}

	public void eliminar(Long id) {
		buscar(id);
		recetaRepository.deleteById(id);
	}
}
