package cl.oursour.receta.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import cl.oursour.receta.dto.RecetaRecomendada;
import cl.oursour.receta.model.Receta;
import cl.oursour.receta.model.RecetaIngrediente;
import cl.oursour.receta.model.TipoReceta;

// Prueba unitaria del cálculo del motor (sin base de datos: no se usan los repositorios)
class MotorRecomendacionTest {

	private final MotorRecomendacion motor = new MotorRecomendacion(null, null);

	private Receta receta(long id, Long... ingredientes) {
		List<RecetaIngrediente> lista = java.util.Arrays.stream(ingredientes)
				.map(i -> new RecetaIngrediente(i, "1 oz")).toList();
		return new Receta(id, "Receta " + id, TipoReceta.COCTEL, "desc", new java.util.ArrayList<>(lista),
				List.of("paso"), 1L);
	}

	@Test
	void calculaPorcentajeYFaltantes() {
		Receta gintonic = receta(1, 11L, 50L, 60L, 30L); // gin, tónica, hielo, limón

		List<RecetaRecomendada> resultado = motor.calcular(List.of(gintonic), Set.of(11L, 50L, 60L));

		assertEquals(75, resultado.get(0).porcentaje());
		assertEquals(List.of(30L), resultado.get(0).faltantes());
	}

	@Test
	void ordenaDeMayorAMenorYDescartaSinCoincidencias() {
		Receta a = receta(1, 1L, 2L);      // 50%
		Receta b = receta(2, 1L);          // 100%
		Receta c = receta(3, 99L);         // 0% -> no aparece

		List<RecetaRecomendada> resultado = motor.calcular(List.of(a, b, c), Set.of(1L));

		assertEquals(2, resultado.size());
		assertEquals(2L, resultado.get(0).receta().getId());
		assertEquals(1L, resultado.get(1).receta().getId());
	}

	@Test
	void sinSeleccionDevuelveTodas() {
		List<RecetaRecomendada> resultado = motor.calcular(List.of(receta(1, 1L), receta(2, 2L)), Set.of());
		assertEquals(2, resultado.size());
	}
}
