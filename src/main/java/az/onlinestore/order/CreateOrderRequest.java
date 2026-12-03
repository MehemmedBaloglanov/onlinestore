package az.onlinestore.order;

import java.util.List;

public record CreateOrderRequest(
        Long userId,
        List<OrderItemRequest> items
) {
}
