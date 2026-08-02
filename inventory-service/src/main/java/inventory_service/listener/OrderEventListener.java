package inventory_service.listener;

import inventory_service.event.OrderCancelEvent;
import inventory_service.event.OrderConfirmationEvent;
import inventory_service.event.OrderPlacedEvent;
import inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
@Slf4j
public class OrderEventListener {

    private final InventoryService service;
    private RabbitTemplate rabbitTemplate;

    public OrderEventListener(InventoryService service) {
        this.service = service;
    }


    @RabbitListener(queues = "inventory-queue")
    public void handlerOrderPlacedEvent(OrderPlacedEvent event) {
        try {

            boolean allProductInStock = event.items().stream()
                    .allMatch(item -> service.isInStock(item.sku(), item.quantity()));

            if (!allProductInStock) {
                cancelOrder(event, "Stock insuficiente");
                return;
            }

            event.items().forEach(item->{
                service.reduceStock(item.sku(), item.quantity());
            });

            OrderConfirmationEvent orderConfirmationEvent   = new OrderConfirmationEvent(
                    event.orderNumber(),
                    event.email()
            );

            rabbitTemplate.convertAndSend("order-events", "order-confirmed", orderConfirmationEvent);

            log.info("Stock descontado para numero de orden: {} ", event.orderNumber());

        } catch (Exception e) {
            log.error("Error inesperado {}", e.getMessage(), e);
            cancelOrder(event, "Error técnico en el procesamiento de inventario");
        }

    }

    private void cancelOrder(OrderPlacedEvent event, String reason) {
        OrderCancelEvent orderCancelEvent = new OrderCancelEvent(
                event.orderNumber(),
                event.email(),
                reason
        );

        rabbitTemplate.convertAndSend("order-events", "order.cancelled", orderCancelEvent);
    }

}
