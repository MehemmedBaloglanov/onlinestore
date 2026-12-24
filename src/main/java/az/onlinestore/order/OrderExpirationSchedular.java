package az.onlinestore.order;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderExpirationSchedular {

    @Scheduled(fixedDelay = 10000)
    void cancelExpiredOrders() {
        log.info("Checking for expired unpaid orders");
    }
}
