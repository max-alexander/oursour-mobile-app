package cl.oursour.catalogo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import cl.oursour.catalogo.repository.IngredienteRepository;
import cl.oursour.catalogo.repository.ProductoRepository;

// Levanta el servicio con H2 en memoria y corre las migraciones de Flyway
@SpringBootTest
class CatalogoServiceApplicationTests {

	@Autowired
	IngredienteRepository ingredienteRepository;

	@Autowired
	ProductoRepository productoRepository;

	@Test
	void flywayCargaLosDatosIniciales() {
		assertEquals(34, ingredienteRepository.count());
		assertEquals(7, productoRepository.count());
	}
}
