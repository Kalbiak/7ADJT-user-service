package br.com.hackathon.userservice.adapters.out.messaging;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RabbitPropsTest {

    @Test
    void shouldExposeConfiguredValues() {
        var p = new RabbitProps("appointments.exchange", "appointments.new", "appointments.queue");
        assertThat(p.exchange()).isEqualTo("appointments.exchange");
        assertThat(p.routingKeyNewAppointment()).isEqualTo("appointments.new");
        assertThat(p.queueNewAppointment()).isEqualTo("appointments.queue");
    }
}
