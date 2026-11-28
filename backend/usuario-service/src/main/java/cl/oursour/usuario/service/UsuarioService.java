package cl.oursour.usuario.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import cl.oursour.usuario.dto.AuthResponse;
import cl.oursour.usuario.dto.LoginRequest;
import cl.oursour.usuario.dto.RegistroRequest;
import cl.oursour.usuario.exception.NegocioException;
import cl.oursour.usuario.model.Rol;
import cl.oursour.usuario.model.Usuario;
import cl.oursour.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

// Lógica de registro y login. El controller solo recibe la petición y llama a estos métodos.
@Service
@RequiredArgsConstructor // constructor con los campos final (inyección de dependencias)
public class UsuarioService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthResponse registrar(RegistroRequest request) {
		String email = request.email().trim().toLowerCase();
		if (usuarioRepository.existsByEmail(email)) {
			throw new NegocioException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
		}
		// Las cuentas creadas desde la app siempre son de consumidor
		Usuario usuario = new Usuario(null, request.nombre().trim(), email,
				passwordEncoder.encode(request.password()), Rol.CONSUMIDOR);
		usuarioRepository.save(usuario);
		return respuesta(usuario);
	}

	public AuthResponse login(LoginRequest request) {
		Usuario usuario = usuarioRepository.findByEmail(request.email().trim().toLowerCase())
				.orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));
		// matches compara la contraseña escrita con el hash BCrypt guardado
		if (!passwordEncoder.matches(request.password(), usuario.getPassword())) {
			throw new NegocioException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
		}
		return respuesta(usuario);
	}

	private AuthResponse respuesta(Usuario usuario) {
		return new AuthResponse(jwtService.generarToken(usuario), usuario.getNombre(), usuario.getEmail(),
				usuario.getRol().name());
	}
}
