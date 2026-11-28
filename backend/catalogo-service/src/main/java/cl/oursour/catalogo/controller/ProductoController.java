package cl.oursour.catalogo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.oursour.catalogo.model.Producto;
import cl.oursour.catalogo.service.CatalogoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/catalogo/productos")
@RequiredArgsConstructor
public class ProductoController {

	private final CatalogoService catalogoService;

	@GetMapping
	public List<Producto> listar() {
		return catalogoService.listarProductos();
	}

	@GetMapping("/{id}")
	public Producto buscar(@PathVariable Long id) {
		return catalogoService.buscarProducto(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Producto crear(@Valid @RequestBody Producto producto) {
		return catalogoService.crearProducto(producto);
	}

	@PutMapping("/{id}")
	public Producto actualizar(@PathVariable Long id, @Valid @RequestBody Producto producto) {
		return catalogoService.actualizarProducto(id, producto);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void eliminar(@PathVariable Long id) {
		catalogoService.eliminarProducto(id);
	}

	// PUT /api/catalogo/productos/1/descontar-stock?cantidad=2  (lo usa pedido-service)
	@PutMapping("/{id}/descontar-stock")
	public Producto descontarStock(@PathVariable Long id, @RequestParam int cantidad) {
		return catalogoService.descontarStock(id, cantidad);
	}
}
