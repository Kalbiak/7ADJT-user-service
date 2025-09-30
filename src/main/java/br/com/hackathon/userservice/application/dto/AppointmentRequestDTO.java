package br.com.hackathon.userservice.application.dto;

import jakarta.validation.constraints.NotBlank;

public record AppointmentRequestDTO(
        @NotBlank String cpf
) {
}
