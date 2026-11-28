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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.oursour.catalogo.model.Ingrediente;
import cl.oursour.catalogo.service.CatalogoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// GET: cualquier usuario con sesión · POST/PUT/DELETE: solo ADMINISTRADOR (lo controla el api-gateway)
@RestController
@RequestMapping("/api/catalogo/ingredientes")
@RequiredArgsConstructor
public class IngredienteController {

	private final CatalogoService catalogoService;

	@GetMapping
	public List<Ingrediente> listar() {
		return catalogoService.listarIngredientes();
	}

	@GetMapping("/{id}")
	public Ingrediente buscar(@PathVariable Long id) {
		return catalogoService.buscarIngrediente(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Ingrediente crear(@Valid @RequestBody Ingrediente ingrediente) {
		return catalogoService.crearIngrediente(ingrediente);
	}

	@PutMapping("/{id}")
	public Ingrediente actualizar(@PathVariable Long id, @Valid @RequestBody Ingrediente ingrediente) {
		return catalogoService.actualizarIngrediente(id, ingrediente);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void eliminar(@PathVariable Long id) {
		catalogoService.eliminarIngrediente(id);
	}
}
