package br.com.hackathon.userservice.adapters.out.messaging;

import org.springframework.amqp.core.*;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(RabbitProps.class)
public class RabbitMQConfig {

    @Bean
    public TopicExchange appointmentsExchange(RabbitProps props) {
        return ExchangeBuilder.topicExchange(props.exchange()).durable(true).build();
    }

}
