package pl.hekkert.library.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthRequest(
        @NotBlank(message = "Username cannot be blank")
        @Size(min = 3, message = "Username must be at least 3 characters long")
        @Size(max = 255, message = "Username must be at most 255 characters long")
        String username,

        @NotBlank(message = "Password cannot be blank")
        @Size(min = 8, message = "Password must be at least 8 characters long")
        @Size(max = 128, message = "Password must be at most 64 characters long")
        String password
) {}
