package az.onlinestore.order;

public record OrderItemRequest(
        Long productId,
        int quantity
) {
}
