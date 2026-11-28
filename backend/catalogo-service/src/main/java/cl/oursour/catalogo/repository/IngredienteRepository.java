package cl.oursour.catalogo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.oursour.catalogo.model.Ingrediente;

public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {

	List<Ingrediente> findAllByOrderByCategoriaAscNombreAsc();
}
