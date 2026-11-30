package cl.oursour.catalogo.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public class NegocioException extends RuntimeException {

	private final HttpStatus status;

	public NegocioException(HttpStatus status, String mensaje) {
		super(mensaje);
		this.status = status;
	}
}
