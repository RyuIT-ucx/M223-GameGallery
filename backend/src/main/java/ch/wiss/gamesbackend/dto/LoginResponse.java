package ch.wiss.gamesbackend.dto;

public record LoginResponse(String token, String username, String role) {
}
