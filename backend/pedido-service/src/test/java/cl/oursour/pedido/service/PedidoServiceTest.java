package cl.oursour.pedido.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import cl.oursour.pedido.client.CatalogoClient;
import cl.oursour.pedido.dto.ItemRequest;
import cl.oursour.pedido.dto.PedidoRequest;
import cl.oursour.pedido.dto.ProductoDto;
import cl.oursour.pedido.exception.NegocioException;
import cl.oursour.pedido.model.Pedido;
import cl.oursour.pedido.repository.PedidoRepository;

class PedidoServiceTest {

	private PedidoRepository repository;
	private CatalogoClient catalogo;
	private PedidoService service;

	@BeforeEach
	void preparar() {
		repository = Mockito.mock(PedidoRepository.class);
		catalogo = Mockito.mock(CatalogoClient.class);
		service = new PedidoService(repository, catalogo);
		when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
		when(catalogo.buscarProducto(1L)).thenReturn(new ProductoDto(1L, "Our Sour Limón", 7990, 25));
	}

	@Test
	void crearCalculaTotalConDespachoYDescuentaStock() {
		PedidoRequest request = new PedidoRequest(List.of(new ItemRequest(1L, 2)), false, "Av. Siempre Viva 123");

		Pedido pedido = service.crear("ana@mail.cl", request);

		assertEquals(15980, pedido.getSubtotal());
		assertEquals(3990, pedido.getDespacho());
		assertEquals(19970, pedido.getTotal());
		assertEquals(Pedido.SOLICITADO, pedido.getEstado());
		verify(catalogo).descontarStock(1L, 2);
	}

	@Test
	void envioGratisSobre50000() {
		PedidoRequest request = new PedidoRequest(List.of(new ItemRequest(1L, 7)), false, "Av. Siempre Viva 123");

		Pedido pedido = service.crear("ana@mail.cl", request);

		assertEquals(0, pedido.getDespacho());
	}

	@Test
	void sinStockNoCreaElPedido() {
		PedidoRequest request = new PedidoRequest(List.of(new ItemRequest(1L, 30)), true, "Tienda");

		assertThrows(NegocioException.class, () -> service.crear("ana@mail.cl", request));
		verify(catalogo, never()).descontarStock(anyLong(), anyInt());
		verify(repository, never()).save(any());
	}
}
