package cl.oursour.usuario.dto;

// Respuesta del login y del registro: el token JWT y los datos que la app muestra
public record AuthResponse(String token, String nombre, String email, String rol) {
}
