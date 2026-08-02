package order_service.service;

import order_service.event.OrderPlacedEvent;
import order_service.model.OutboxEvent;

import java.util.List;

public interface OutboxEventService {
    // Método para guardar eventos de órdenes creadas
    void saveOrderPlacedEvent(OrderPlacedEvent event, boolean isProcessed);

    List<OutboxEvent> getPendingEvents();

    void markAsProcessed(Long id);

}