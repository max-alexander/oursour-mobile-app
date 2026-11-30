package cl.oursour.usuario.dto;

public record AuthResponse(String token, String nombre, String email, String rol) {
}
