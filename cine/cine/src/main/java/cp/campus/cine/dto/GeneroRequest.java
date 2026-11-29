package cp.campus.cine.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GeneroRequest(
        @NotBlank
        @Size(max = 100)
        String nombre
) {
}
