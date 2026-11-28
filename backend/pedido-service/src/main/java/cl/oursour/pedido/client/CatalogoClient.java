package cl.oursour.pedido.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import cl.oursour.pedido.dto.ProductoDto;
import cl.oursour.pedido.exception.NegocioException;

// Comunicación entre microservicios: pedido-service le pregunta a catalogo-service por HTTP
@Component
public class CatalogoClient {

	private final RestClient restClient;

	public CatalogoClient(@LoadBalanced RestClient.Builder builder) {
		this.restClient = builder.baseUrl("http://catalogo-service").build();
	}

	public ProductoDto buscarProducto(Long id) {
		try {
			return restClient.get().uri("/api/catalogo/productos/{id}", id).retrieve().body(ProductoDto.class);
		} catch (RestClientResponseException e) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "El producto " + id + " no existe");
		}
	}

	public void descontarStock(Long id, int cantidad) {
		restClient.put().uri("/api/catalogo/productos/{id}/descontar-stock?cantidad={c}", id, cantidad)
				.retrieve().toBodilessEntity();
	}
}
