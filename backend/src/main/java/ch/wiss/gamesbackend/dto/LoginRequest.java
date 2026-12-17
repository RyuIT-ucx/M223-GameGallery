package ch.wiss.gamesbackend.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Schreib deinen Namen.")
        String username,

        @NotBlank(message = "Schreib dein Passwort.")
        String password
) {
}
