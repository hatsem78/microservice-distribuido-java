package order_service.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import order_service.event.OrderCancelEvent;
import order_service.event.OrderConfirmationEvent;
import order_service.model.OrderStatus;
import order_service.service.OrderService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
@Slf4j
public class OrderEventListener {

    private final OrderService service;

    @RabbitListener(queues = "order-confirmed-queue")
    public void handlerOrderConfirmedEvent(OrderConfirmationEvent event) {
        if (event.orderNumber() == null) {
            log.error("❌ OrderConfirmedEvent con orderNumber null. Descartando.");
            return;
        }
        service.updateOrderStatus(event.orderNumber(), OrderStatus.CONFIRMED);
    }

    @RabbitListener(queues = "order-cancelled-queue")
    private void handlerCancelOrder(OrderCancelEvent event) {
        if (event.orderNumber() == null) {
            log.error("❌ OrderCancelledEvent con orderNumber null. Descartando.");
            return;
        }
        service.updateOrderStatus(event.orderNumber(), OrderStatus.CANCELLED);
    }
}
