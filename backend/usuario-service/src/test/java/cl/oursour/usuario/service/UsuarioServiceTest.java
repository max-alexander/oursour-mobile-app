package cl.oursour.usuario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import cl.oursour.usuario.dto.AuthResponse;
import cl.oursour.usuario.dto.LoginRequest;
import cl.oursour.usuario.dto.RegistroRequest;
import cl.oursour.usuario.exception.NegocioException;
import cl.oursour.usuario.model.Rol;
import cl.oursour.usuario.model.Usuario;
import cl.oursour.usuario.repository.UsuarioRepository;

// Pruebas unitarias: el repositorio es un "mock" (falso), así no se necesita base de datos
class UsuarioServiceTest {

	private UsuarioRepository repository;
	private BCryptPasswordEncoder encoder;
	private UsuarioService service;

	@BeforeEach
	void preparar() {
		repository = Mockito.mock(UsuarioRepository.class);
		encoder = new BCryptPasswordEncoder();
		JwtService jwt = new JwtService("clave-secreta-solo-para-los-tests-123456", 60000);
		service = new UsuarioService(repository, encoder, jwt);
	}

	@Test
	void registrarGuardaPasswordCifradaYRolConsumidor() {
		when(repository.existsByEmail("ana@mail.cl")).thenReturn(false);

		AuthResponse respuesta = service.registrar(new RegistroRequest("Ana", "Ana@Mail.cl", "secreto1"));

		ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
		verify(repository).save(guardado.capture());
		assertEquals("ana@mail.cl", guardado.getValue().getEmail());
		assertNotEquals("secreto1", guardado.getValue().getPassword());
		assertEquals(Rol.CONSUMIDOR, guardado.getValue().getRol());
		assertNotNull(respuesta.token());
	}

	@Test
	void registrarConCorreoRepetidoLanzaConflicto() {
		when(repository.existsByEmail(any())).thenReturn(true);

		NegocioException e = assertThrows(NegocioException.class,
				() -> service.registrar(new RegistroRequest("Ana", "ana@mail.cl", "secreto1")));
		assertEquals(HttpStatus.CONFLICT, e.getStatus());
	}

	@Test
	void loginCorrectoDevuelveToken() {
		Usuario usuario = new Usuario(1L, "Ana", "ana@mail.cl", encoder.encode("secreto1"), Rol.CONSUMIDOR);
		when(repository.findByEmail("ana@mail.cl")).thenReturn(Optional.of(usuario));

		AuthResponse respuesta = service.login(new LoginRequest("ana@mail.cl", "secreto1"));

		assertEquals("CONSUMIDOR", respuesta.rol());
		assertNotNull(respuesta.token());
	}

	@Test
	void loginConPasswordIncorrectaLanzaNoAutorizado() {
		Usuario usuario = new Usuario(1L, "Ana", "ana@mail.cl", encoder.encode("secreto1"), Rol.CONSUMIDOR);
		when(repository.findByEmail("ana@mail.cl")).thenReturn(Optional.of(usuario));

		NegocioException e = assertThrows(NegocioException.class,
				() -> service.login(new LoginRequest("ana@mail.cl", "otra")));
		assertEquals(HttpStatus.UNAUTHORIZED, e.getStatus());
	}
}
