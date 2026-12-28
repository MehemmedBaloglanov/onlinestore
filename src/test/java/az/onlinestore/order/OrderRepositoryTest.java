package az.onlinestore.order;

import az.onlinestore.user.User;
import az.onlinestore.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import static org.assertj.core.api.Assertions.assertThat;


import java.time.LocalDateTime;
import java.util.List;

@Testcontainers
@DataJpaTest
class OrderRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findExpired_shouldReturnOrder_whenCreatedBeforeLimit(){
        saveNewOrder();
        List<Order> expire = orderRepository.findByStatusAndCreatedAtBefore(OrderStatus.CREATED, LocalDateTime.now().plusMinutes(1));
        assertThat(expire).hasSize(1);
    }

    @Test
    void findExpired_shouldReturnNothing_whenOrderIsRecent(){
        saveNewOrder();
        List<Order> expire = orderRepository.findByStatusAndCreatedAtBefore(OrderStatus.CREATED, LocalDateTime.now().minusMinutes(1));
        assertThat(expire).isEmpty();
    }

    private void saveNewOrder(){
        User user = new User("Mehemmed","Baloglanov","test@gmail.com");
        userRepository.save(user);
        Order order = new Order(user);
        orderRepository.save(order);
    }
}