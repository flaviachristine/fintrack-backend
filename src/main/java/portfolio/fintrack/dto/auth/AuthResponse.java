package portfolio.fintrack.dto.auth;

public record AuthResponse(
    String name,
    String email,
    String token
) {
}
