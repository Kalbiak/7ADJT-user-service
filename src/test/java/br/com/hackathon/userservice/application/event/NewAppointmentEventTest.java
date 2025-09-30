package br.com.hackathon.userservice.application.event;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NewAppointmentEventTest {

    @Test
    void record_shouldExposeAllComponents() {
        var e = NewAppointmentEvent.of("12345678900");
        assertThat(e.cpf()).isEqualTo("12345678900");
        assertThat(e.requestedAt()).isNotNull();
        assertThat(e.correlationId()).isNotBlank();
    }
}
