package cl.oursour.receta.dto;

import java.util.List;

import jakarta.validation.constraints.NotNull;

public record RecomendarRequest(@NotNull List<Long> ingredientes) {
}
