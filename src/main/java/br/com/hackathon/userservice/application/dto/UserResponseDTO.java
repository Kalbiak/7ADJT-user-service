package br.com.hackathon.userservice.application.dto;

import java.time.LocalDate;

public record UserResponseDTO(
        Long id, String type, String name, String document, String email,
        String phone, String birthDate, String specialty, String notes,
        String created, String updated
) {
}
