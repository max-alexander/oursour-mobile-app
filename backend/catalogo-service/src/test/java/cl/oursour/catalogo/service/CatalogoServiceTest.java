package cl.oursour.catalogo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;

import cl.oursour.catalogo.exception.NegocioException;
import cl.oursour.catalogo.model.Producto;
import cl.oursour.catalogo.repository.IngredienteRepository;
import cl.oursour.catalogo.repository.ProductoRepository;

class CatalogoServiceTest {

	private ProductoRepository productoRepository;
	private IngredienteRepository ingredienteRepository;
	private CatalogoService service;

	@BeforeEach
	void preparar() {
		productoRepository = Mockito.mock(ProductoRepository.class);
		ingredienteRepository = Mockito.mock(IngredienteRepository.class);
		service = new CatalogoService(ingredienteRepository, productoRepository);
		// save devuelve el mismo producto que recibe
		when(productoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
	}

	@Test
	void descontarStockRestaLaCantidad() {
		Producto producto = new Producto(1L, "Our Sour Limón", "Base", 7990, 10, 1L);
		when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

		Producto resultado = service.descontarStock(1L, 3);

		assertEquals(7, resultado.getStock());
	}

	@Test
	void descontarMasQueElStockLanzaConflicto() {
		Producto producto = new Producto(1L, "Our Sour Limón", "Base", 7990, 2, 1L);
		when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

		NegocioException e = assertThrows(NegocioException.class, () -> service.descontarStock(1L, 5));
		assertEquals(HttpStatus.CONFLICT, e.getStatus());
	}

	@Test
	void eliminarIngredienteUsadoPorProductoLanzaConflicto() {
		when(ingredienteRepository.findById(1L)).thenReturn(Optional.of(new cl.oursour.catalogo.model.Ingrediente()));
		when(productoRepository.existsByIngredienteId(1L)).thenReturn(true);

		assertThrows(NegocioException.class, () -> service.eliminarIngrediente(1L));
	}
}
