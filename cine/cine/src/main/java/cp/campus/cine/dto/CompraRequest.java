package cp.campus.cine.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record CompraRequest(
        @NotEmpty
        @Size(max = 20)
        List<@NotNull @Valid BoletoRequest> boletos
) {
}
