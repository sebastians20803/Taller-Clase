package cp.campus.cine.dto;

public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
