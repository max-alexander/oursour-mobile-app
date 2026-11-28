package cl.oursour.usuario.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.oursour.usuario.dto.AuthResponse;
import cl.oursour.usuario.dto.LoginRequest;
import cl.oursour.usuario.dto.RegistroRequest;
import cl.oursour.usuario.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// Endpoints públicos (no piden token): crear cuenta e iniciar sesión
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final UsuarioService usuarioService;

	// POST /api/auth/registro  {"nombre": "...", "email": "...", "password": "..."}
	@PostMapping("/registro")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthResponse registrar(@Valid @RequestBody RegistroRequest request) {
		return usuarioService.registrar(request);
	}

	// POST /api/auth/login  {"email": "...", "password": "..."}
	@PostMapping("/login")
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {
		return usuarioService.login(request);
	}
}
