package kz.fcb.echo.core.htmlpagesfetchingunit.config;


import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {


    @Value("${spring.rabbitmq.dlx}")
    private String dlx;

    @Value("${spring.rabbitmq.dlq}")
    private String dlq;

    @Value("${spring.rabbitmq.queue}")
    private String routingKey;

    @Value("${spring.rabbitmq.output-exchange}")
    private String outputExchange;

    @Value("${spring.rabbitmq.output-routing-key}")
    private String outputRoutingKey;


    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(this.outputExchange);
        rabbitTemplate.setRoutingKey(this.outputRoutingKey);
        return rabbitTemplate;
    }

    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(this.dlx, true, false);
    }

    @Bean
    Queue deadLetterQueue() {
        return new Queue(this.dlq, true, false, false);
    }

    @Bean
    Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue())
                .to(deadLetterExchange())
                .with(this.routingKey);
    }

}
