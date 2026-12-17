package ch.wiss.gamesbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank
        @Size(min = 3, max = 20)
        String username,

        @NotNull
        @Pattern(regexp = "\\p{Print}{8,64}")
        String password
) {
}
