package cl.oursour.receta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import cl.oursour.receta.dto.Metricas;
import cl.oursour.receta.dto.RecetaRecomendada;
import cl.oursour.receta.model.Receta;
import cl.oursour.receta.service.MetricaService;
import cl.oursour.receta.service.MotorRecomendacion;
import cl.oursour.receta.service.RecetaService;

// Levanta el servicio con H2 en memoria y las migraciones de Flyway
@SpringBootTest
class RecetaServiceApplicationTests {

	@Autowired
	RecetaService recetaService;

	@Autowired
	MotorRecomendacion motor;

	@Autowired
	MetricaService metricaService;

	@Test
	void flywayCargaLasRecetasConIngredientesYPasos() {
		List<Receta> recetas = recetaService.listar();
		assertEquals(15, recetas.size());
		Receta piscoSour = recetas.get(0);
		assertEquals("Pisco Sour Tradicional", piscoSour.getTitulo());
		assertEquals(5, piscoSour.getIngredientes().size());
		assertEquals("Agregar el pisco, Our Sour Limón y la clara a la coctelera.", piscoSour.getPasos().get(0));
	}

	@Test
	void recomendarRegistraMetricas() {
		// Pisco (10), Our Sour Limón (1), Clara (62), Angostura (63), Hielo (60) = Pisco Sour completo
		List<RecetaRecomendada> resultado = motor.recomendar(List.of(10L, 1L, 62L, 63L, 60L));
		assertEquals(100, resultado.get(0).porcentaje());
		recetaService.verDetalle(1L);

		Metricas metricas = metricaService.obtener();
		assertFalse(metricas.ingredientes().isEmpty());
		assertEquals("1,10,60,62,63", metricas.combinaciones().get(0).valor());
		assertEquals("Pisco Sour Tradicional", metricas.recetas().get(0).valor());
		assertEquals(1, metricas.totalBusquedas());
		assertEquals(7, metricas.busquedasPorDia().size());
		assertEquals(1, metricas.busquedasPorDia().get(6).total()); // hoy

		metricaService.reiniciar();
		assertEquals(0, metricaService.obtener().totalBusquedas());
	}
}
