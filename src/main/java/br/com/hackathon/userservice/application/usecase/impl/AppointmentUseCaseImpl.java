package br.com.hackathon.userservice.application.usecase.impl;

import br.com.hackathon.userservice.application.event.NewAppointmentEvent;
import br.com.hackathon.userservice.application.port.in.AppointmentUseCase;
import br.com.hackathon.userservice.application.port.in.UserUseCase;
import br.com.hackathon.userservice.application.port.out.AppointmentEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentUseCaseImpl implements AppointmentUseCase {

    private final UserUseCase userUseCase;
    private final AppointmentEventPublisher eventPublisher;

    @Override
    public void requestByCpf(String cpf) {
        // monta evento
        var event = NewAppointmentEvent.of(cpf);

        //  publica no broker
        eventPublisher.publishNewAppointment(event);

        log.info("Agendamento solicitado para CPF={} correlationId={}", event.cpf(), event.correlationId());
    }
}
