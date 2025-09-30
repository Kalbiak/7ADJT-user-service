package br.com.hackathon.userservice.adapters.out.messaging;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hackathon.messaging")
public record RabbitProps(
        String exchange,
        String routingKeyNewAppointment,
        String queueNewAppointment
) {
}
