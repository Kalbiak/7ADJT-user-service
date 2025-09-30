package br.com.hackathon.userservice.adapters.out.messaging;

import br.com.hackathon.userservice.application.event.NewAppointmentEvent;
import br.com.hackathon.userservice.application.port.out.AppointmentEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQAppointmentEventPublisher implements AppointmentEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final RabbitProps props;

    @Override
    public void publishNewAppointment(NewAppointmentEvent event) {
        rabbitTemplate.convertAndSend(
                props.exchange(),
                props.routingKeyNewAppointment(),
                event
        );
        log.debug("Evento publicado: exchange={} rk={} cpf={} corr={}",
                props.exchange(), props.routingKeyNewAppointment(), event.cpf(), event.correlationId());
    }
}
