package az.onlinestore.order;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class OrderExpirationScheduler {
    private final OrderService orderService;
    private final Duration paymentTimeout;

    public OrderExpirationScheduler(OrderService orderService,
                                    @Value("${app.order.payment-timeout}") Duration paymentTimeout) {
        this.orderService = orderService;
        this.paymentTimeout = paymentTimeout;
    }

    @Scheduled(fixedDelay = 10000)
    void cancelExpiredOrders() {
        LocalDateTime createdBefore = LocalDateTime.now().minus(paymentTimeout);
        List<Long> expiredOrderIds = orderService.findExpiredOrderIds(createdBefore);
        if (!expiredOrderIds.isEmpty()) {
            log.info("Found {} expired unpaid orders", expiredOrderIds.size());
        }
        for (Long orderId : expiredOrderIds) {
            try {
                orderService.cancel(orderId);
            } catch (RuntimeException ex) {
                log.warn("Could not cancel expired order {}: {}", orderId, ex.getMessage());
            }
        }
    }
}
