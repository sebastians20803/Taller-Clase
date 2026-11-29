package cp.campus.cine.dto;

public record PeliculaResponse(
        Long id,
        String titulo,
        Integer duracionMinutos,
        String clasificacion,
        Long generoId,
        String nombreGenero
) {
}
