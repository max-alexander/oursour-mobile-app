package cl.oursour.receta.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import cl.oursour.receta.dto.ConteoMetrica;
import cl.oursour.receta.model.Evento;

public interface EventoRepository extends JpaRepository<Evento, Long> {

	// SELECT valor, COUNT(*) FROM eventos WHERE tipo = ? GROUP BY valor ORDER BY COUNT(*) DESC
	@Query("""
			SELECT new cl.oursour.receta.dto.ConteoMetrica(e.valor, COUNT(e))
			FROM Evento e
			WHERE e.tipo = :tipo
			GROUP BY e.valor
			ORDER BY COUNT(e) DESC
			""")
	List<ConteoMetrica> contarPorTipo(String tipo, Pageable pageable);

	long countByTipo(String tipo);

	List<Evento> findByTipoAndFechaAfter(String tipo, LocalDateTime desde);
}
