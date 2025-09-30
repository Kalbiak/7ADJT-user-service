package br.com.hackathon.userservice.adapters.in.web.payload;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserResponsePayloadTest {

    @Test
    void shouldExposeAllFields() {
        var p = new UserResponsePayload(
                10L, "PACIENTE", "Ana", "123", "a@a.com",
                "111", "2000-10-20", "CLINICO", "n",
                "2024-01-01T00:00:00Z", "2024-01-02T00:00:00Z"
        );
        assertThat(p.id()).isEqualTo(10L);
        assertThat(p.type()).isEqualTo("PACIENTE");
        assertThat(p.name()).isEqualTo("Ana");
        assertThat(p.document()).isEqualTo("123");
        assertThat(p.email()).isEqualTo("a@a.com");
        assertThat(p.phone()).isEqualTo("111");
        assertThat(p.birthDate()).isEqualTo("2000-10-20");
        assertThat(p.specialty()).isEqualTo("CLINICO");
        assertThat(p.notes()).isEqualTo("n");
        assertThat(p.created()).isEqualTo("2024-01-01T00:00:00Z");
        assertThat(p.updated()).isEqualTo("2024-01-02T00:00:00Z");
    }
}
