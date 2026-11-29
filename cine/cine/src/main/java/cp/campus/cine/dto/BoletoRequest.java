package cp.campus.cine.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BoletoRequest(
        @NotNull
        @Positive
        Long funcionId,

        @NotNull
        @Positive
        @Max(50)
        Integer fila,

        @NotNull
        @Positive
        @Max(50)
        Integer numero
) {
}
