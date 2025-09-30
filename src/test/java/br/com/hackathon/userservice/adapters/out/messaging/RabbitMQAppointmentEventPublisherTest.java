package br.com.hackathon.userservice.adapters.out.messaging;

import br.com.hackathon.userservice.application.event.NewAppointmentEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RabbitMQAppointmentEventPublisherTest {

    @Test
    void publishNewAppointment_shouldSendToExchangeAndRoutingKey() {
        RabbitTemplate tpl = mock(RabbitTemplate.class);
        RabbitProps props = new RabbitProps("appointments.exchange","appointments.new","appointments.queue");
        RabbitMQAppointmentEventPublisher pub = new RabbitMQAppointmentEventPublisher(tpl, props);

        NewAppointmentEvent evt =
                new NewAppointmentEvent("12345678900", OffsetDateTime.parse("2024-01-01T00:00:00Z"), "corr-1");

        pub.publishNewAppointment(evt);

        ArgumentCaptor<Object> payload = ArgumentCaptor.forClass(Object.class);
        verify(tpl).convertAndSend(eq("appointments.exchange"), eq("appointments.new"), payload.capture());

        assertThat(payload.getValue()).isInstanceOf(NewAppointmentEvent.class);
        NewAppointmentEvent sent = (NewAppointmentEvent) payload.getValue();
        assertThat(sent.cpf()).isEqualTo("12345678900");
        assertThat(sent.correlationId()).isEqualTo("corr-1");
    }
}
