package cp.campus.cine.dto;

public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        String rol
) {
}
