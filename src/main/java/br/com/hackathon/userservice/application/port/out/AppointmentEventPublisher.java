package br.com.hackathon.userservice.application.port.out;

import br.com.hackathon.userservice.application.event.NewAppointmentEvent;

public interface AppointmentEventPublisher {
    void publishNewAppointment(NewAppointmentEvent event);
}
