package az.onlinestore.order;

import az.onlinestore.product.Category;
import az.onlinestore.product.Product;
import az.onlinestore.product.ProductRepository;
import az.onlinestore.user.User;
import az.onlinestore.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void cancel_shouldThrow_whenOrderDoesNotExist(){
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(()->orderService.cancel(999L)).isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void cancel_shouldRestoreStock_whenOrderIsCancelled(){
        Category category = new Category("Geyim");
        Product product = new Product("Kişi köynəyi", "Pambıq, ağ rəng, M ölçü", new BigDecimal("49.90"), 5, category);
        User user = new User("Mehemmed", "Baloglanov", "mehemmedbaloglanov199@gmail.com");
        Order order = new Order(user);
        order.addItem(2,product);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        orderService.cancel(1L);
        assertThat(product.getStockQuantity()).isEqualTo(7);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }
}