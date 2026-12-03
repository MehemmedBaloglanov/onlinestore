package az.onlinestore.order;

import az.onlinestore.product.Product;
import az.onlinestore.product.ProductNotFoundException;
import az.onlinestore.product.ProductRepository;
import az.onlinestore.user.User;
import az.onlinestore.user.UserNotFoundException;
import az.onlinestore.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;


    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        if(request.items() == null || request.items().isEmpty()){
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new UserNotFoundException(request.userId()));
        Order order = new Order(user);
        List<OrderItemRequest> items = request.items();
        for (OrderItemRequest item : items) {
            Product product = productRepository.findById(item.productId())
                    .orElseThrow(() -> new ProductNotFoundException(item.productId()));

            product.decreaseStock(item.quantity());
            order.addItem(item.quantity(), product);
        }
        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        return mapToResponse(order);
    }

    private OrderItemResponse mapToItemResponse(OrderItem item) {
        return new OrderItemResponse(item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getTotalPrice());
    }

    private OrderResponse mapToResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                order.getItems().stream().map(
                        this::mapToItemResponse
                ).toList());
    }
}
