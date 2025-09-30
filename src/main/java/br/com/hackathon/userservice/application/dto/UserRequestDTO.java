package br.com.hackathon.userservice.application.dto;

import br.com.hackathon.userservice.domain.model.UserType;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UserRequestDTO(
        String name, String email, String type, String document,
        String phone, LocalDate birthDate, String specialty, String notes
) {
}
