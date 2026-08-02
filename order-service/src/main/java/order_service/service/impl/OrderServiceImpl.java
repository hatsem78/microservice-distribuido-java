package order_service.service.impl;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import order_service.dto.OrderRequest;
import order_service.dto.OrderResponse;
import order_service.event.OrderPlacedEvent;
import order_service.exception.ResourceNotFoundException;
import order_service.mapper.OrderMapper;
import order_service.model.Order;
import order_service.model.OrderStatus;
import order_service.repository.OrderRepository;
import order_service.service.OrderService;
import order_service.service.OutboxEventService;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@RefreshScope
public class OrderServiceImpl implements OrderService {

    @Value("${order.enabled:true}")
    private boolean ordersEnabled;

    private final OutboxEventService outboxEventService;

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    //    private final InventoryClient inventoryClient;
    private final RabbitTemplate rabbitTemplate;

    public OrderResponse fallbackMethod(OrderRequest orderRequest, String userId, Throwable throwable) {
//        return CompletableFuture.supplyAsync(() -> {
//            log.error("Circuit Breaker activado causa: {}", throwable.getMessage());
//            throw new RuntimeException("El servicio de inventario no responde. Por favor intente más tarde");
//        });
        log.error("Circuit Breaker activado causa: {}", throwable.getMessage());
        throw new RuntimeException("El servicio de inventario no responde. Por favor intente más tarde");

    }

    @Override
    @Transactional
//    @CircuitBreaker(name = "inventory", fallbackMethod = "fallbackMethod")
//    @Retry(name = "inventory")
//    @TimeLimiter(name = "inventory")
    public OrderResponse placeOrder(OrderRequest orderRequest, String userId) {

//        return CompletableFuture.supplyAsync(() -> {
//
//        });
        log.info("Colocando nueva orden...");

        if (!ordersEnabled) {
            log.warn("Pedido rechazado: Servicio deshabilitado por configuración.");
            throw new RuntimeException("El servicio de pedidos está actualmente en mantenimiento. Intente más tarde");
        }


//        for (var item : order.getOrderLineItemsList()) {
//            String sku = item.getSku();
//            Integer quantity = item.getQuantity();
//            try {
//                inventoryClient.reduceStock(sku, quantity);
//            } catch (Exception e) {
//                log.error("Error al reducir stock para el producto {}: {}", sku, e.getMessage());
//                throw new IllegalArgumentException("No se pudo procesar la orden: Stock insuficiente o " +
//                        "error de inventario");
//            }
//        }
        Order order = orderMapper.toOrder(orderRequest);
        order.setStatus(OrderStatus.PLACED);
        order.setUserId(userId);
        order.setOrderNumber(UUID.randomUUID().toString());

        // Guardamos y capturamos la entidad persistida
        Order savedOrder = orderRepository.save(order);
        log.info("Orden guardada con éxito. ID: {}", savedOrder.getId());

        List<OrderPlacedEvent.OrderItemEvent> orderItemEvents =
                order.getOrderLineItemsList().stream()
                        .map(item -> new OrderPlacedEvent.OrderItemEvent(
                                item.getSku(),
                                item.getPrice().toString(),
                                item.getQuantity()

                        )).toList();

        OrderPlacedEvent event = new OrderPlacedEvent(
                savedOrder.getOrderNumber(), orderRequest.getEmail(), orderItemEvents
        );

        boolean sentToRabbit = false;
        try {
            rabbitTemplate.convertAndSend("order-event", "order.placed", event);
            sentToRabbit = true;
            log.info("🚀 Mensaje enviado inmediatamente a RabbitMQ: {}", savedOrder.getOrderNumber());
        } catch (AmqpException e) {
            log.error("⚠️ RabbitMQ caído. El Outbox asegurará el envío posterior para la orden: {}", savedOrder.getOrderNumber());
        }
        outboxEventService.saveOrderPlacedEvent(event, sentToRabbit);
        log.info("Eventos enviados a RabbitMQ para la orden: {}", savedOrder.getOrderNumber());
        return orderMapper.toOrderResponse(savedOrder);
    }

    @Override
    public List<OrderResponse> getOrders(String userId, boolean isAdmin) {
        List<Order> orders;
        if (isAdmin) {
            orders = orderRepository.findAll();
        } else {
            orders = orderRepository.findByUserId(userId);
        }
        return orders.stream()
                .map(orderMapper::toOrderResponse)
                .toList();
    }

//    @Override
//    @Transactional(readOnly = true)
//    public List<OrderResponse> getAllOrders() {
//        return orderRepository.findAll().stream()
//                .map(orderMapper::toOrderResponse)
//                .toList();
//    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden", "id", id));
        return orderMapper.toOrderResponse(order);
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Orden", "id", id);
        }
        orderRepository.deleteById(id);
        log.info("Orden eliminada. ID: {}", id);
    }

    @Override
    @Transactional
    public void updateOrderStatus(String orderNumber, OrderStatus newStatus) {
        orderRepository.findByOrderNumber(orderNumber).ifPresentOrElse(
                order -> {
                    order.setStatus(newStatus);
                    orderRepository.save(order);
                    log.info("Estado actualizado en DB para la orden: {}", orderNumber);
                },
                () -> {
                    log.error("No se encontró la orden {} para actualizar", orderNumber);
                }
        );
    }
}
