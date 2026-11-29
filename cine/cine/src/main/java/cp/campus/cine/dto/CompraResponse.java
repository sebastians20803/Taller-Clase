package cp.campus.cine.dto;

import java.math.BigDecimal;
import java.util.List;

public record CompraResponse(
        Long id,
        String cliente,
        BigDecimal subtotal,
        BigDecimal descuento,
        BigDecimal total,
        List<BoletoResponse> boletos
) {
}
