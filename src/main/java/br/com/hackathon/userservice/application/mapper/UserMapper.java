package br.com.hackathon.userservice.application.mapper;

import br.com.hackathon.userservice.application.dto.UserRequestDTO;
import br.com.hackathon.userservice.application.dto.UserResponseDTO;
import br.com.hackathon.userservice.domain.model.User;
import br.com.hackathon.userservice.domain.model.UserType;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public final class UserMapper {
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    private UserMapper() {
    }

    public static User toDomain(UserRequestDTO d) {
        return User.builder()
                .type(UserType.valueOf(d.type()))
                .name(d.name())
                .document(d.document())
                .email(d.email())
                .phone(d.phone())
                .birthDate(d.birthDate())
                .specialty(d.specialty())
                .notes(d.notes())
                .build();
    }

    public static UserResponseDTO toResponse(User u) {
        var created = u.getCreatedAt() == null ? null : u.getCreatedAt().toString();
        var updated = u.getLastModifiedAt() == null ? null : u.getLastModifiedAt().toString();
        return new UserResponseDTO(
                u.getId(), u.getType().name(), u.getName(), u.getDocument(), u.getEmail(),
                u.getPhone(),
                u.getBirthDate() == null ? null : u.getBirthDate().toString(),
                u.getSpecialty(), u.getNotes(), created, updated
        );
    }
}
