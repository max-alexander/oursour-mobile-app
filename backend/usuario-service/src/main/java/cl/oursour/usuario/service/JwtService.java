package cl.oursour.usuario.service;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import cl.oursour.usuario.model.Usuario;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

// Genera el token JWT que la app envía en cada petición ("Authorization: Bearer <token>").
// El API Gateway valida el token con la misma clave secreta.
@Service
public class JwtService {

	private final SecretKey clave;
	private final long duracionMs;

	public JwtService(@Value("${jwt.secret}") String secreto, @Value("${jwt.duracion-ms}") long duracionMs) {
		this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
		this.duracionMs = duracionMs;
	}

	public String generarToken(Usuario usuario) {
		Date ahora = new Date();
		return Jwts.builder()
				.subject(usuario.getEmail())          // quién es
				.claim("rol", usuario.getRol().name()) // qué puede hacer
				.claim("nombre", usuario.getNombre())
				.issuedAt(ahora)
				.expiration(new Date(ahora.getTime() + duracionMs))
				.signWith(clave)
				.compact();
	}
}
