package cl.oursour.receta.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.oursour.receta.dto.EventoRequest;
import cl.oursour.receta.dto.Metricas;
import cl.oursour.receta.dto.RecetaRecomendada;
import cl.oursour.receta.dto.RecomendarRequest;
import cl.oursour.receta.model.Receta;
import cl.oursour.receta.service.MetricaService;
import cl.oursour.receta.service.MotorRecomendacion;
import cl.oursour.receta.service.RecetaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recetas")
@RequiredArgsConstructor
public class RecetaController {

	private final RecetaService recetaService;
	private final MotorRecomendacion motorRecomendacion;
	private final MetricaService metricaService;

	@GetMapping
	public List<Receta> listar() {
		return recetaService.listar();
	}

	@GetMapping("/{id}")
	public Receta detalle(@PathVariable Long id) {
		return recetaService.verDetalle(id);
	}

	// POST /api/recetas/recomendar  {"ingredientes": [10, 1, 62]}
	@PostMapping("/recomendar")
	public List<RecetaRecomendada> recomendar(@Valid @RequestBody RecomendarRequest request) {
		return motorRecomendacion.recomendar(request.ingredientes());
	}

	// POST /api/recetas/busquedas  {"valor": "gin"}
	@PostMapping("/busquedas")
	@ResponseStatus(HttpStatus.CREATED)
	public void registrarBusqueda(@Valid @RequestBody EventoRequest request) {
		metricaService.registrarBusqueda(request.valor());
	}

	// Solo ADMINISTRADOR (lo controla el api-gateway)
	@GetMapping("/metricas")
	public Metricas metricas() {
		return metricaService.obtener();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Receta crear(@Valid @RequestBody Receta receta) {
		return recetaService.crear(receta);
	}

	@PutMapping("/{id}")
	public Receta actualizar(@PathVariable Long id, @Valid @RequestBody Receta receta) {
		return recetaService.actualizar(id, receta);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void eliminar(@PathVariable Long id) {
		recetaService.eliminar(id);
	}
}
