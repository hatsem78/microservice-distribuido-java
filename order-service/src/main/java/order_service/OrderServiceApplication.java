package order_service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import order_service.event.OrderPlacedEvent;
import order_service.model.OutboxEvent;
import order_service.service.OutboxEventService;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@SpringBootApplication
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class OrderServiceApplication {

    private final RabbitTemplate rabbitTemplate;
    private final OutboxEventService outboxEventService;
    private final ObjectMapper mapper;

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }


    @Scheduled(fixedDelay = 10000)
    public void relayMessage() {
        List<OutboxEvent> pendingEvents = outboxEventService.getPendingEvents();
        if (!pendingEvents.isEmpty()) {
            log.info("Replay: Detectados {} mensajes pendientes.", pendingEvents.size());
            for (OutboxEvent event : pendingEvents) {
                try {
                    OrderPlacedEvent original = mapper.readValue(
                            event.getPayload(), OrderPlacedEvent.class
                    );

                    rabbitTemplate.convertAndSend("order-events", "order.placed", original);
                    outboxEventService.markAsProcessed(event.getId());
                    log.info("Mensaje recuperado y enviado: {}", event.getAggregateId());
                } catch (JacksonException e) {
                    log.info("Error deserializar el evento {}: {}", event.getId(), e.getMessage(), e);
                } catch (AmqpException e) {
                    log.info("Falló el reintento para {}: {}.", event.getAggregateId(), e.getMessage(), e);
                }
            }
        }
    }

}
