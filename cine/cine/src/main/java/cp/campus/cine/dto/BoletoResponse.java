package cp.campus.cine.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BoletoResponse(
        Long id,
        Long funcionId,
        String tituloPelicula,
        String nombreSala,
        LocalDateTime fechaHora,
        Integer fila,
        Integer numero,
        BigDecimal precioUnitario
) {
}
