package order_service.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import order_service.event.OrderPlacedEvent;
import order_service.model.OutboxEvent;
import order_service.repository.OutBoxEventRepository;
import order_service.service.OutboxEventService;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxEventServiceImpl implements OutboxEventService {

    private final OutBoxEventRepository repository;
    private final ObjectMapper mapper;

    @Override
    public void saveOrderPlacedEvent(OrderPlacedEvent event, boolean isProcessed) {
        String payload = mapper.writeValueAsString(event);
        OutboxEvent outboxEvent = OutboxEvent.builder()
                .aggregateId(event.orderNumber())
                .type("ORDER_PLACED")
                .payload(payload)
                .createdAt(LocalDateTime.now())
                .processed(isProcessed)
                .build();
        repository.save(outboxEvent);
        log.info("Evento asegurado en Outbox: {}", event.orderNumber());
    }

    @Override
    public List<OutboxEvent> getPendingEvents() {
        return repository.findByProcessedFalse();
    }

    @Override
    public void markAsProcessed(Long id) {
        repository.findById(id).ifPresent(event -> {
            event.setProcessed(true);
            repository.save(event);
            log.info("✅ Evento {} marcado como procesado", id);
        });
    }
}
