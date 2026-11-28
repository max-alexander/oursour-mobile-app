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

// El gateway es la única puerta de entrada: aquí se decide quién puede llamar a cada endpoint.
// Las reglas se revisan de arriba hacia abajo y gana la primera que coincide.
@Configuration
public class SecurityConfig {

	private static final String ADMIN = "ADMINISTRADOR";

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFiltro jwtFiltro) throws Exception {
		return http
				.csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						// Página de error interna (si no, un 403 se transforma en 401)
						.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
						// Públicos: crear cuenta, iniciar sesión y estado del gateway
						.requestMatchers("/api/auth/**", "/actuator/health").permitAll()
						// Solo pedido-service descuenta stock (llamándolo directo, no por el gateway)
						.requestMatchers("/api/catalogo/productos/*/descontar-stock").denyAll()
						// Solo administrador
						.requestMatchers(HttpMethod.GET, "/api/recetas/metricas").hasRole(ADMIN)
						.requestMatchers(HttpMethod.GET, "/api/pedidos").hasRole(ADMIN)
						.requestMatchers(HttpMethod.PUT, "/api/pedidos/*/estado").hasRole(ADMIN)
						// Explorar catálogo y recetas: también los invitados (sin token)
						.requestMatchers(HttpMethod.GET, "/api/catalogo/**", "/api/recetas/**").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/recetas/recomendar", "/api/recetas/busquedas").permitAll()
						// Crear, editar y eliminar del catálogo y recetas: solo administrador
						.requestMatchers("/api/catalogo/**", "/api/recetas/**").hasRole(ADMIN)
						// Pedidos: cualquier usuario con sesión iniciada
						.anyRequest().authenticated())
				// Sin token (o token inválido) en una ruta protegida -> 401 en vez de un formulario de login
				.exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
				.addFilterBefore(jwtFiltro, UsernamePasswordAuthenticationFilter.class)
				.build();
	}
}
