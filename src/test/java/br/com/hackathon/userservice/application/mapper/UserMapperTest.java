package br.com.hackathon.userservice.application.mapper;

import br.com.hackathon.userservice.application.dto.UserRequestDTO;
import br.com.hackathon.userservice.domain.model.User;
import br.com.hackathon.userservice.domain.model.UserType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    @Test
    void toDomain_shouldMapAllFields() {
        var dto = new UserRequestDTO(
                "Ana", "a@a.com", "PATIENT", "123", "111",
                LocalDate.parse("2000-10-20"), "Pediatria", "n"
        );

        var d = UserMapper.toDomain(dto);
        assertThat(d.getType()).isEqualTo(UserType.PATIENT);
        assertThat(d.getName()).isEqualTo("Ana");
        assertThat(d.getDocument()).isEqualTo("123");
        assertThat(d.getEmail()).isEqualTo("a@a.com");
        assertThat(d.getPhone()).isEqualTo("111");
        assertThat(d.getBirthDate()).hasToString("2000-10-20");
        assertThat(d.getSpecialty()).isEqualTo("Pediatria");
        assertThat(d.getNotes()).isEqualTo("n");
    }

    @Test
    void toResponse_shouldMapWithAndWithoutDates() {
        var u = User.builder()
                .id(7L).type(UserType.DOCTOR).name("Bob").document("DOC")
                .email("b@b.com").phone("999").birthDate(LocalDate.parse("1990-05-10"))
                .specialty("CARDIO").notes("obs")
                .createdAt(OffsetDateTime.parse("2024-01-01T10:00:00Z"))
                .lastModifiedAt(OffsetDateTime.parse("2024-02-01T11:00:00Z"))
                .build();

        var r = UserMapper.toResponse(u);
        assertThat(r.id()).isEqualTo(7L);
        assertThat(r.type()).isEqualTo("DOCTOR");

        // null dates
        var u2 = User.builder().id(8L).type(UserType.PATIENT).name("Ana").document("X").build();
        var r2 = UserMapper.toResponse(u2);
        assertThat(r2.created()).isNull();
        assertThat(r2.updated()).isNull();
    }
}
