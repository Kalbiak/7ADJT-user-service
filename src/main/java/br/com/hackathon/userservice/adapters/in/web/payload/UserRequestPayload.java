package br.com.hackathon.userservice.adapters.in.web.payload;

import jakarta.validation.constraints.*;

public record UserRequestPayload(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 180) String email,
        @NotBlank String type,
        @NotBlank String document,
        @Size(max = 32) String phone,
        @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}") String birthDate,
        @Size(max = 80) String specialty,
        @Size(max = 4000) String notes
) {
}
