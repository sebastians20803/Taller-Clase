package cp.campus.cine.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FuncionRequest(
        @NotNull
        @Positive
        Long peliculaId,

        @NotNull
        @Positive
        Long salaId,

        @NotNull
        @Future
        LocalDateTime fechaHora,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 17, fraction = 2)
        BigDecimal precio
) {
}
