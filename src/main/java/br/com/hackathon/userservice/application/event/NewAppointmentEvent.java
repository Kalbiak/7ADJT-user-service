package br.com.hackathon.userservice.application.event;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NewAppointmentEvent(
        String cpf,
        OffsetDateTime requestedAt,
        String correlationId
) {
    public static NewAppointmentEvent of(String cpf) {
        return new NewAppointmentEvent(
                cpf,
                OffsetDateTime.now(),
                UUID.randomUUID().toString()
        );
    }
}
