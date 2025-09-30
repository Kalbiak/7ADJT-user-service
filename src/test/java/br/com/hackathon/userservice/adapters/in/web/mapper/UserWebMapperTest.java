package br.com.hackathon.userservice.adapters.in.web.mapper;

import br.com.hackathon.userservice.adapters.in.web.payload.UserRequestPayload;
import br.com.hackathon.userservice.application.dto.UserResponseDTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserWebMapperTest {

    @Test
    void toDto_shouldMapAllFields() {
        var payload = new UserRequestPayload(
                "Ana",
                "ana@mail.com",
                "PACIENTE",
                "123",
                "111",
                "2000-10-20",
                "CLINICO",
                "obs"
        );

        var dto = UserWebMapper.toDto(payload);
        assertThat(dto.name()).isEqualTo("Ana");
        assertThat(dto.email()).isEqualTo("ana@mail.com");
        assertThat(dto.type()).isEqualTo("PACIENTE");
        assertThat(dto.document()).isEqualTo("123");
        assertThat(dto.phone()).isEqualTo("111");
        assertThat(dto.birthDate()).hasToString("2000-10-20");
        assertThat(dto.specialty()).isEqualTo("CLINICO");
        assertThat(dto.notes()).isEqualTo("obs");
    }

    @Test
    void toDto_shouldHandleNullBirthDate() {
        var payload = new UserRequestPayload("n", "e@mail.com", "T", "doc", null, null, null, null);
        var dto = UserWebMapper.toDto(payload);
        assertThat(dto.birthDate()).isNull();
    }

    @Test
    void toPayload_shouldMapAllFields() {
        var d = new UserResponseDTO(
                10L, "MEDICO", "Bob", "doc", "b@b.com", "999",
                "1988-01-01", "CARDIO", "n",
                "2024-01-01T10:00:00Z", "2024-01-02T11:00:00Z"
        );
        var p = UserWebMapper.toPayload(d);
        assertThat(p.id()).isEqualTo(10L);
        assertThat(p.type()).isEqualTo("MEDICO");
        assertThat(p.name()).isEqualTo("Bob");
        assertThat(p.document()).isEqualTo("doc");
        assertThat(p.email()).isEqualTo("b@b.com");
        assertThat(p.phone()).isEqualTo("999");
        assertThat(p.birthDate()).isEqualTo("1988-01-01");
        assertThat(p.specialty()).isEqualTo("CARDIO");
        assertThat(p.notes()).isEqualTo("n");
        assertThat(p.created()).isEqualTo("2024-01-01T10:00:00Z");
        assertThat(p.updated()).isEqualTo("2024-01-02T11:00:00Z");
    }
}
