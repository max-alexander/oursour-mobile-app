package cl.oursour.receta.dto;

import java.util.List;

import jakarta.validation.constraints.NotNull;

// {"ingredientes": [10, 1, 62]}  ids de los ingredientes que el usuario tiene en casa
public record RecomendarRequest(@NotNull List<Long> ingredientes) {
}
