package cp.campus.cine.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FuncionResponse(
        Long id,
        Long peliculaId,
        String tituloPelicula,
        Long salaId,
        String nombreSala,
        LocalDateTime fechaHora,
        BigDecimal precio
) {
}
