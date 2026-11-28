package cl.oursour.gateway;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

// Prueba las reglas de seguridad del gateway (sin llegar a los microservicios)
@SpringBootTest
class ApiGatewayApplicationTests {

	@Autowired
	WebApplicationContext context;

	MockMvc mvc;

	@BeforeEach
	void preparar() {
		mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
	}

	private String token(String rol) {
		return "Bearer " + Jwts.builder().subject("ana@mail.cl").claim("rol", rol)
				.expiration(new Date(System.currentTimeMillis() + 60000))
				.signWith(Keys.hmacShaKeyFor("clave-secreta-solo-para-los-tests-123456".getBytes(StandardCharsets.UTF_8)))
				.compact();
	}

	@Test
	void pedidosSinTokenResponde401() throws Exception {
		mvc.perform(get("/api/pedidos/mis-pedidos")).andExpect(status().isUnauthorized());
	}

	@Test
	void tokenFalsoResponde401() throws Exception {
		mvc.perform(get("/api/pedidos/mis-pedidos").header("Authorization", "Bearer abc.def.ghi"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void consumidorNoPuedeCrearProductos() throws Exception {
		mvc.perform(post("/api/catalogo/productos").header("Authorization", token("CONSUMIDOR")))
				.andExpect(status().isForbidden());
	}

	@Test
	void consumidorNoPuedeVerMetricas() throws Exception {
		mvc.perform(get("/api/recetas/metricas").header("Authorization", token("CONSUMIDOR")))
				.andExpect(status().isForbidden());
	}

	@Test
	void nadiePuedeDescontarStockDesdeAfuera() throws Exception {
		mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
				.put("/api/catalogo/productos/1/descontar-stock").header("Authorization", token("ADMINISTRADOR")))
				.andExpect(status().isForbidden());
	}
}
