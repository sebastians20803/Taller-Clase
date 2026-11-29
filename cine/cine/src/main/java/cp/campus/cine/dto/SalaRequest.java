package cp.campus.cine.dto;

import cp.campus.cine.entity.TipoSala;
import jakarta.validation.constraints.*;

public record SalaRequest(
        @NotBlank
        @Size(max = 50)
        String nombre,

        @NotNull
        @Positive
        @Max(50)
        Integer filas,

        @NotNull
        @Positive
        @Max(50)
        Integer asientosPorFila,

        @NotNull
        TipoSala tipo
) {
}
