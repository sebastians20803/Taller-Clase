package cp.campus.cine.dto;

import jakarta.validation.constraints.*;

public record PeliculaRequest(
        @NotBlank
        @Size(max = 150)
        String titulo,

        @NotNull
        @Positive
        @Max(600)
        Integer duracionMinutos,

        @NotBlank
        @Pattern(regexp = "TODOS|\\+7|\\+12|\\+15|\\+18")
        String clasificacion,

        @NotNull
        @Positive
        Long generoId
) {
}
