package br.com.hackathon.userservice.application.usecase.impl;

import br.com.hackathon.userservice.application.event.NewAppointmentEvent;
import br.com.hackathon.userservice.application.port.in.UserUseCase;
import br.com.hackathon.userservice.application.port.out.AppointmentEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AppointmentUseCaseImplTest {

    @Test
    void requestByCpf_shouldPublishEventWithCpf_andCorrelation_andRequestedAt() {
        var userUC = mock(UserUseCase.class); // não é usado na lógica atual, mas faz parte do ctor
        var publisher = mock(AppointmentEventPublisher.class);
        var uc = new AppointmentUseCaseImpl(userUC, publisher);

        uc.requestByCpf("12345678900");

        var cap = ArgumentCaptor.forClass(NewAppointmentEvent.class);
        verify(publisher).publishNewAppointment(cap.capture());
        var evt = cap.getValue();
        assertThat(evt.cpf()).isEqualTo("12345678900");
        assertThat(evt.requestedAt()).isNotNull();
        assertThat(evt.correlationId()).isNotBlank();
    }
}
