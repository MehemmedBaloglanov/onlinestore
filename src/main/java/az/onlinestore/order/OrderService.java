package az.onlinestore.order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderService {

    OrderResponse createOrder(CreateOrderRequest request);

    Page<OrderResponse> getByUserId(Long userId, Pageable pageable);

    OrderResponse getById(Long id);

    OrderResponse pay(Long id);

    OrderResponse ship(Long id);

    OrderResponse deliver(Long id);

    OrderResponse cancel(Long id);

    List<Long> findExpiredOrderIds(LocalDateTime createdBefore);
}
