package cl.oursour.pedido.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import cl.oursour.pedido.client.CatalogoClient;
import cl.oursour.pedido.dto.ItemRequest;
import cl.oursour.pedido.dto.PedidoRequest;
import cl.oursour.pedido.dto.ProductoDto;
import cl.oursour.pedido.exception.NegocioException;
import cl.oursour.pedido.model.Pedido;
import cl.oursour.pedido.model.PedidoItem;
import cl.oursour.pedido.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PedidoService {

	private final PedidoRepository pedidoRepository;
	private final CatalogoClient catalogoClient;

	public Pedido crear(String usuarioEmail, PedidoRequest request) {
		// 1. Se consulta cada producto al catálogo para usar el precio real y revisar el stock
		List<PedidoItem> items = new ArrayList<>();
		int subtotal = 0;
		for (ItemRequest item : request.items()) {
			ProductoDto producto = catalogoClient.buscarProducto(item.productoId());
			if (producto.stock() < item.cantidad()) {
				throw new NegocioException(HttpStatus.CONFLICT, "Stock insuficiente de " + producto.nombre());
			}
			items.add(new PedidoItem(producto.id(), producto.nombre(), producto.precio(), item.cantidad()));
			subtotal += producto.precio() * item.cantidad();
		}

		// 2. Se descuenta el stock en catalogo-service
		for (PedidoItem item : items) {
			catalogoClient.descontarStock(item.getProductoId(), item.getCantidad());
		}

		// 3. Se calcula el despacho y se guarda el pedido
		int despacho = ReglasDespacho.calcular(subtotal, request.retiroEnTienda());
		Pedido pedido = new Pedido(null, usuarioEmail, LocalDateTime.now(),
				request.retiroEnTienda() ? "Retiro en tienda" : "Despacho a domicilio",
				request.direccion(), subtotal, despacho, subtotal + despacho, Pedido.SOLICITADO, items);
		return pedidoRepository.save(pedido);
	}

	public List<Pedido> misPedidos(String usuarioEmail) {
		return pedidoRepository.findByUsuarioEmailOrderByFechaDesc(usuarioEmail);
	}

	public List<Pedido> todos() {
		return pedidoRepository.findAllByOrderByFechaDesc();
	}

	public Pedido buscar(Long id) {
		return pedidoRepository.findById(id)
				.orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
	}

	public Pedido cambiarEstado(Long id, String estado) {
		if (!estado.equals(Pedido.SOLICITADO) && !estado.equals(Pedido.EN_PREPARACION)) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Estado inválido");
		}
		Pedido pedido = buscar(id);
		pedido.setEstado(estado);
		return pedidoRepository.save(pedido);
	}
}
