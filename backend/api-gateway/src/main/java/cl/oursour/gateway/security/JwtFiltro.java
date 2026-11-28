package cl.oursour.gateway.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

// Se ejecuta en cada petición: si trae "Authorization: Bearer <token>" y el token es válido,
// deja al usuario autenticado con su rol y le pasa su correo a los microservicios.
@Component
public class JwtFiltro extends OncePerRequestFilter {

	public static final String HEADER_EMAIL = "X-Usuario-Email";

	private final SecretKey clave;

	public JwtFiltro(@Value("${jwt.secret}") String secreto) {
		this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String header = request.getHeader("Authorization");

		if (header == null || !header.startsWith("Bearer ")) {
			chain.doFilter(request, response); // sin token: Spring Security decide si la ruta es pública
			return;
		}

		try {
			// Verifica la firma y la fecha de expiración; si algo falla lanza JwtException
			Claims claims = Jwts.parser().verifyWith(clave).build()
					.parseSignedClaims(header.substring(7))
					.getPayload();
			String email = claims.getSubject();
			String rol = claims.get("rol", String.class);

			// "ROLE_ADMINISTRADOR" es lo que revisa hasRole("ADMINISTRADOR") en SecurityConfig
			var autenticacion = new UsernamePasswordAuthenticationToken(email, null,
					List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
			SecurityContextHolder.getContext().setAuthentication(autenticacion);

			chain.doFilter(new ConCorreo(request, email), response);
		} catch (JwtException e) {
			// Token inválido o vencido: se sigue sin autenticar y la ruta protegida responde 401
			chain.doFilter(request, response);
		}
	}

	// Copia de la petición que agrega el header X-Usuario-Email (el cliente no lo puede falsificar)
	static class ConCorreo extends HttpServletRequestWrapper {

		private final String email;

		ConCorreo(HttpServletRequest request, String email) {
			super(request);
			this.email = email;
		}

		@Override
		public String getHeader(String nombre) {
			return HEADER_EMAIL.equalsIgnoreCase(nombre) ? email : super.getHeader(nombre);
		}

		@Override
		public Enumeration<String> getHeaders(String nombre) {
			return HEADER_EMAIL.equalsIgnoreCase(nombre) ? Collections.enumeration(List.of(email))
					: super.getHeaders(nombre);
		}

		@Override
		public Enumeration<String> getHeaderNames() {
			List<String> nombres = Collections.list(super.getHeaderNames()).stream()
					.filter(n -> !HEADER_EMAIL.equalsIgnoreCase(n))
					.collect(java.util.stream.Collectors.toList());
			nombres.add(HEADER_EMAIL);
			return Collections.enumeration(nombres);
		}
	}
}
