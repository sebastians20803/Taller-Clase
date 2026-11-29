package cp.campus.cine.dto;

public record SalaResponse(
        Long id,
        String nombre,
        Integer filas,
        Integer asientosPorFila,
        String tipo
) {
}
