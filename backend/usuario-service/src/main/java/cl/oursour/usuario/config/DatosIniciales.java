package cl.oursour.usuario.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import cl.oursour.usuario.model.Rol;
import cl.oursour.usuario.model.Usuario;
import cl.oursour.usuario.repository.UsuarioRepository;

// Al iniciar el servicio crea el administrador de prueba si no existe (datos ficticios)
@Configuration
public class DatosIniciales {

	@Bean
	CommandLineRunner crearAdmin(UsuarioRepository repository, PasswordEncoder encoder) {
		return args -> {
			if (!repository.existsByEmail("admin@oursour.cl")) {
				repository.save(new Usuario(null, "Administrador", "admin@oursour.cl",
						encoder.encode("admin123"), Rol.ADMINISTRADOR));
			}
		};
	}
}
