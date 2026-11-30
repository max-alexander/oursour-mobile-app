package cl.oursour.catalogo.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// devuelve {"mensaje": "..."} para mostrarlo en la app
@RestControllerAdvice
public class ManejadorErrores {

	@ExceptionHandler(NegocioException.class)
	public ResponseEntity<Map<String, String>> negocio(NegocioException e) {
		return ResponseEntity.status(e.getStatus()).body(Map.of("mensaje", e.getMessage()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> validacion(MethodArgumentNotValidException e) {
		String mensaje = e.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("mensaje", mensaje));
	}
}
