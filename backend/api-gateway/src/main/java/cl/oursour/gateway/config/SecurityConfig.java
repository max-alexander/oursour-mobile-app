package cl.oursour.gateway.config;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import cl.oursour.gateway.security.JwtFiltro;

// aquí se define quién puede llamar a cada endpoint (gana la primera regla que calce)
@Configuration
public class SecurityConfig {

	private static final String ADMIN = "ADMINISTRADOR";

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFiltro jwtFiltro) throws Exception {
		return http
				.csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						// sin esto un 403 termina saliendo como 401
						.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
						.requestMatchers("/api/auth/**", "/actuator/health").permitAll()
						// el stock lo descuenta solo pedido-service, directo y no por el gateway
						.requestMatchers("/api/catalogo/productos/*/descontar-stock").denyAll()
						.requestMatchers(HttpMethod.GET, "/api/recetas/metricas").hasRole(ADMIN)
						.requestMatchers(HttpMethod.GET, "/api/pedidos").hasRole(ADMIN)
						.requestMatchers(HttpMethod.PUT, "/api/pedidos/*/estado").hasRole(ADMIN)
						// catálogo y recetas se pueden ver sin login (invitado)
						.requestMatchers(HttpMethod.GET, "/api/catalogo/**", "/api/recetas/**").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/recetas/recomendar").permitAll()
						.requestMatchers("/api/catalogo/**", "/api/recetas/**").hasRole(ADMIN)
						.anyRequest().authenticated())
				// sin token -> 401 en vez del form de login
				.exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
				.addFilterBefore(jwtFiltro, UsernamePasswordAuthenticationFilter.class)
				.build();
	}
}
