package az.onlinestore.order;

public interface OrderService {

    OrderResponse createOrder(CreateOrderRequest request);

    OrderResponse getById(Long id);

    OrderResponse pay(Long id);

    OrderResponse ship(Long id);

    OrderResponse deliver(Long id);

    OrderResponse cancel(Long id);
}
