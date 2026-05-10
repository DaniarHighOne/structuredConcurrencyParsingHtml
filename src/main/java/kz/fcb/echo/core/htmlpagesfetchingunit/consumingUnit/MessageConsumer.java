package kz.fcb.echo.core.htmlpagesfetchingunit.consumingUnit;


import com.fasterxml.jackson.databind.ObjectMapper;
import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchRequestDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.domain.FetchResultDTO;
import kz.fcb.echo.core.htmlpagesfetchingunit.service.FetchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MessageConsumer {

    private final ObjectMapper objectMapper;
    private final RabbitTemplate rabbitTemplate;
    private final FetchService fetchService;


    public MessageConsumer(ObjectMapper objectMapper, RabbitTemplate rabbitTemplate,
                           @Qualifier("StructConcurrencyFetchService")FetchService fetchService) {
        this.objectMapper = objectMapper;
        this.rabbitTemplate = rabbitTemplate;
        this.fetchService = fetchService;
    }

    @RabbitListener( bindings =
    @QueueBinding(
            exchange = @Exchange(value = "${spring.rabbitmq.exchange}"),
            key = "${spring.rabbitmq.routing-key}",
            value = @Queue(name = "${spring.rabbitmq.queue}",
                     arguments = {
                              @Argument(name = "x-dead-letter-exchange", value = "${spring.rabbitmq.dlx}"),
                              @Argument(name = "x-max-priority",value = "10", type = "java.lang.Integer"),
                     })
    ), concurrency = "1"
    )
    public void listen(Message message) {

        try {

            FetchRequestDTO request = this.objectMapper.readValue(message.getBody(), FetchRequestDTO.class);
            //log.info("Received message: {}", request.getUrl());

            FetchResultDTO resultDTO = this.fetchService.fetch(request);

            Message outputMessage = new Message(this.objectMapper.writeValueAsBytes(resultDTO), message.getMessageProperties());

            this.rabbitTemplate.send(outputMessage);

        } catch (Exception ex) {
           // log.error("Error while processing message: %s".formatted(message.toString()), ex);
            throw new AmqpRejectAndDontRequeueException(ex);
        }
    }
}
