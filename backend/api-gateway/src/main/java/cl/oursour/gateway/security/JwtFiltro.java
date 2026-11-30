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

// si viene un token válido deja al usuario autenticado y le pasa el correo a los servicios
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
			chain.doFilter(request, response);
			return;
		}

		try {
			Claims claims = Jwts.parser().verifyWith(clave).build()
					.parseSignedClaims(header.substring(7))
					.getPayload();
			String email = claims.getSubject();
			String rol = claims.get("rol", String.class);

			// hasRole("ADMINISTRADOR") busca ROLE_ADMINISTRADOR
			var autenticacion = new UsernamePasswordAuthenticationToken(email, null,
					List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
			SecurityContextHolder.getContext().setAuthentication(autenticacion);

			chain.doFilter(new ConCorreo(request, email), response);
		} catch (JwtException e) {
			// token malo o vencido: sigue sin autenticar y la ruta protegida da 401
			chain.doFilter(request, response);
		}
	}

	// agrega X-Usuario-Email, así el cliente no lo puede mandar falso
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
