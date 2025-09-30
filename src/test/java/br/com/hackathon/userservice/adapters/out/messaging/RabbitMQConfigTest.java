package br.com.hackathon.userservice.adapters.out.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.TopicExchange;

import static org.assertj.core.api.Assertions.assertThat;

class RabbitMQConfigTest {

    @Test
    void appointmentsExchange_shouldCreateDurableTopicExchange() {
        var cfg = new RabbitMQConfig();
        var props = new RabbitProps("x-appointments", "rk", "q");
        TopicExchange ex = cfg.appointmentsExchange(props);
        assertThat(ex.getName()).isEqualTo("x-appointments");
        assertThat(ex.isDurable()).isTrue();
    }
}
