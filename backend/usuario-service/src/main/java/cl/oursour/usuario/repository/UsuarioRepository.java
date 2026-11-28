package cl.oursour.usuario.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.oursour.usuario.model.Usuario;

// JpaRepository ya trae save, findById, findAll, deleteById, etc.
// Spring genera la consulta a partir del nombre del método
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	Optional<Usuario> findByEmail(String email);

	boolean existsByEmail(String email);
}
