package cl.oursour.receta.dto;

import jakarta.validation.constraints.NotBlank;

// {"valor": "gin"}  texto que el usuario buscó en la app
public record EventoRequest(@NotBlank String valor) {
}
