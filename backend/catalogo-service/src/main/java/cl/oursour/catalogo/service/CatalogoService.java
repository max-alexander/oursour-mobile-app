package cl.oursour.catalogo.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.oursour.catalogo.exception.NegocioException;
import cl.oursour.catalogo.model.Ingrediente;
import cl.oursour.catalogo.model.Producto;
import cl.oursour.catalogo.repository.IngredienteRepository;
import cl.oursour.catalogo.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CatalogoService {

	private final IngredienteRepository ingredienteRepository;
	private final ProductoRepository productoRepository;

	// ---------- Ingredientes ----------

	public List<Ingrediente> listarIngredientes() {
		return ingredienteRepository.findAllByOrderByCategoriaAscNombreAsc();
	}

	public Ingrediente buscarIngrediente(Long id) {
		return ingredienteRepository.findById(id)
				.orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Ingrediente no encontrado"));
	}

	public Ingrediente crearIngrediente(Ingrediente ingrediente) {
		ingrediente.setId(null); // el id lo genera la base de datos
		return ingredienteRepository.save(ingrediente);
	}

	public Ingrediente actualizarIngrediente(Long id, Ingrediente datos) {
		Ingrediente ingrediente = buscarIngrediente(id);
		ingrediente.setNombre(datos.getNombre());
		ingrediente.setCategoria(datos.getCategoria());
		return ingredienteRepository.save(ingrediente);
	}

	public void eliminarIngrediente(Long id) {
		buscarIngrediente(id);
		if (productoRepository.existsByIngredienteId(id)) {
			throw new NegocioException(HttpStatus.CONFLICT, "No se puede eliminar: está asociado a un producto");
		}
		ingredienteRepository.deleteById(id);
	}

	// ---------- Productos ----------

	public List<Producto> listarProductos() {
		return productoRepository.findAll();
	}

	public Producto buscarProducto(Long id) {
		return productoRepository.findById(id)
				.orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
	}

	public Producto crearProducto(Producto producto) {
		buscarIngrediente(producto.getIngredienteId()); // valida que el ingrediente exista
		producto.setId(null);
		return productoRepository.save(producto);
	}

	public Producto actualizarProducto(Long id, Producto datos) {
		Producto producto = buscarProducto(id);
		buscarIngrediente(datos.getIngredienteId());
		producto.setNombre(datos.getNombre());
		producto.setDescripcion(datos.getDescripcion());
		producto.setPrecio(datos.getPrecio());
		producto.setStock(datos.getStock());
		producto.setIngredienteId(datos.getIngredienteId());
		return productoRepository.save(producto);
	}

	public void eliminarProducto(Long id) {
		buscarProducto(id);
		productoRepository.deleteById(id);
	}

	// Lo llama pedido-service al confirmar un pedido
	@Transactional
	public Producto descontarStock(Long id, int cantidad) {
		Producto producto = buscarProducto(id);
		if (cantidad <= 0) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor a 0");
		}
		if (producto.getStock() < cantidad) {
			throw new NegocioException(HttpStatus.CONFLICT, "Stock insuficiente de " + producto.getNombre());
		}
		producto.setStock(producto.getStock() - cantidad);
		return productoRepository.save(producto);
	}
}
