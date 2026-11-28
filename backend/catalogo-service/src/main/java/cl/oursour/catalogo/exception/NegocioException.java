package cl.oursour.catalogo.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

// Error de negocio con el código HTTP que se debe devolver (ej: 409 si el correo ya existe)
@Getter
public class NegocioException extends RuntimeException {

	private final HttpStatus status;

	public NegocioException(HttpStatus status, String mensaje) {
		super(mensaje);
		this.status = status;
	}
}
