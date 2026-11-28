package cl.oursour.pedido.dto;

// Datos del producto que devuelve catalogo-service (solo los campos que se usan)
public record ProductoDto(Long id, String nombre, Integer precio, Integer stock) {
}
