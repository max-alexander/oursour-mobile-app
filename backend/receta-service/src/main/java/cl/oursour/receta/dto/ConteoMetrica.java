package cl.oursour.receta.dto;

// Una fila del resultado agrupado: el valor y cuántas veces aparece
public record ConteoMetrica(String valor, Long total) {
}
