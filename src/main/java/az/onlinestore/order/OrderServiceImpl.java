package az.onlinestore.order;

import az.onlinestore.product.Product;
import az.onlinestore.product.ProductNotFoundException;
import az.onlinestore.product.ProductRepository;
import az.onlinestore.user.User;
import az.onlinestore.user.UserNotFoundException;
import az.onlinestore.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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
        if (request.items() == null || request.items().isEmpty()) {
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
    public Page<OrderResponse> getByUserId(Long userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        return orderRepository.findByUserId(userId, pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        Order order = findOrder(id);
        return mapToResponse(order);
    }


    @Override
    @Transactional
    public OrderResponse pay(Long id) {
        Order order = findOrder(id);
        order.pay();
        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse ship(Long id) {
        Order order = findOrder(id);
        order.ship();
        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse deliver(Long id) {
        Order order = findOrder(id);
        order.deliver();
        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse cancel(Long id) {
        Order order = findOrder(id);
        order.cancel();

        for (OrderItem orderItem : order.getItems()) {
            orderItem.getProduct().increaseStock(orderItem.getQuantity());
        }

        return mapToResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> findExpiredOrderIds(LocalDateTime createdBefore) {
        return orderRepository.findByStatusAndCreatedAtBefore(OrderStatus.CREATED, createdBefore)
                .stream()
                .map(Order::getId).toList();
    }


    private Order findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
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
