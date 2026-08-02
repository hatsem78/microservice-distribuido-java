package order_service.mapper;

import order_service.dto.OrderLineItemsRequest;
import order_service.dto.OrderLineItemsResponse;
import order_service.dto.OrderRequest;
import order_service.dto.OrderResponse;
import order_service.model.Order;
import order_service.model.OrderLineItems;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    // 1. De Request a Entidad
    Order toOrder(OrderRequest orderRequest);

    // (MapStruct usará este método para convertir cada elemento de la lista del Request)
    OrderLineItems toOrderLineItems(OrderLineItemsRequest orderLineItemsRequest);


    // 2. De Entidad a Response
    OrderResponse toOrderResponse(Order order);

    // (MapStruct usará este método para convertir cada elemento de la lista hacia el Response)
    OrderLineItemsResponse toOrderLineItemsResponse(OrderLineItems orderLineItems);
}
