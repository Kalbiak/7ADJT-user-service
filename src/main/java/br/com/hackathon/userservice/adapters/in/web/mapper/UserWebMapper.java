package br.com.hackathon.userservice.adapters.in.web.mapper;

import br.com.hackathon.userservice.adapters.in.web.payload.*;
import br.com.hackathon.userservice.application.dto.*;

import java.time.LocalDate;

public final class UserWebMapper {
    private UserWebMapper() {
    }

    public static UserRequestDTO toDto(UserRequestPayload p) {
        return new UserRequestDTO(
                p.name(),
                p.email(),
                p.type(),
                p.document(),
                p.phone(),
                p.birthDate() == null ? null : LocalDate.parse(p.birthDate()),
                p.specialty(),
                p.notes()
        );
    }

    public static UserResponsePayload toPayload(UserResponseDTO d) {
        return new UserResponsePayload(
                d.id(), d.type(), d.name(), d.document(), d.email(),
                d.phone(), d.birthDate(), d.specialty(), d.notes(),
                d.created(), d.updated()
        );
    }
}
