package order_service.service;

import order_service.dto.OrderRequest;
import order_service.dto.OrderResponse;
import order_service.model.OrderStatus;

import java.util.List;

public interface OrderService {
    //    CompletableFuture<OrderResponse> placeOrder(OrderRequest orderRequest, String userId); // Create
    OrderResponse placeOrder(OrderRequest orderRequest, String userId); // Create

//    List<OrderResponse> getAllOrders();                  // Read All

    List<OrderResponse> getOrders(String userId, boolean isAdmin);  // Read All x userId

    OrderResponse getOrderById(Long id);                 // Read One

    void deleteOrder(Long id);                           // Delete

    void updateOrderStatus(String orderNumber, OrderStatus newStatus);
}