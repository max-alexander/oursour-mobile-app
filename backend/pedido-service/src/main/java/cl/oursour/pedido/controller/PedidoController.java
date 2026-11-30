package cl.oursour.pedido.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.oursour.pedido.dto.EstadoRequest;
import cl.oursour.pedido.dto.PedidoRequest;
import cl.oursour.pedido.model.Pedido;
import cl.oursour.pedido.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// el gateway manda el correo del token en X-Usuario-Email
@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

	private final PedidoService pedidoService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Pedido crear(@RequestHeader("X-Usuario-Email") String email, @Valid @RequestBody PedidoRequest request) {
		return pedidoService.crear(email, request);
	}

	@GetMapping("/mis-pedidos")
	public List<Pedido> misPedidos(@RequestHeader("X-Usuario-Email") String email) {
		return pedidoService.misPedidos(email);
	}

	@GetMapping
	public List<Pedido> todos() {
		return pedidoService.todos();
	}

	@GetMapping("/{id}")
	public Pedido buscar(@PathVariable Long id) {
		return pedidoService.buscar(id);
	}

	@PutMapping("/{id}/estado")
	public Pedido cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest request) {
		return pedidoService.cambiarEstado(id, request.estado());
	}
}
