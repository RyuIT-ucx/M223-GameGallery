package ch.wiss.gamesbackend.dto;

import ch.wiss.gamesbackend.model.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdminUserUpdateDTO(
        @NotBlank
        @Size(min = 3, max = 20)
        String username,

        @Pattern(regexp = "\\p{Print}{8,64}")
        String password,

        @NotNull
        Role role,

        @NotNull
        Long version
) {
}
