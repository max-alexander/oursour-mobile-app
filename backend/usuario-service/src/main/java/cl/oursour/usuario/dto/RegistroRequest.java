package cl.oursour.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos que envía la app para crear una cuenta. Las anotaciones validan el JSON (@Valid en el controller)
public record RegistroRequest(
		@NotBlank(message = "El nombre es obligatorio") String nombre,
		@NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no tiene un formato válido") String email,
		@Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String password) {
}
