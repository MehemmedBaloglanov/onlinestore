package az.onlinestore.order;

import az.onlinestore.product.Category;
import az.onlinestore.product.InsufficientStockException;
import az.onlinestore.product.Product;
import az.onlinestore.product.ProductRepository;
import az.onlinestore.user.User;
import az.onlinestore.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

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

    @Test
    void createOrder_shouldNotSaveOrder_whenStockIsInsufficient(){
        Category category = new Category("Geyim");
        Product product = new Product("Kişi köynəyi", "Pambıq, ağ rəng, M ölçü", new BigDecimal("49.90"), 5, category);
        User user = new User("Mehemmed", "Baloglanov", "mehemmedbaloglanov199@gmail.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        OrderItemRequest orderItemRequest = new OrderItemRequest(1L,6);
        CreateOrderRequest createOrderRequest = new CreateOrderRequest(1L, List.of(orderItemRequest));
        assertThatThrownBy(()->orderService.createOrder(createOrderRequest)).isInstanceOf(InsufficientStockException.class);
        verify(orderRepository,never()).save(any());
    }

    @Test
    void createOrder_shouldDecreaseStock_whenStockIsAvailable(){
        Category category = new Category("Geyim");
        Product product = new Product("Kişi köynəyi", "Pambıq, ağ rəng, M ölçü", new BigDecimal("49.90"), 5, category);
        User user = new User("Mehemmed", "Baloglanov", "mehemmedbaloglanov199@gmail.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any())).thenAnswer(call->call.getArgument(0));
        OrderItemRequest orderItemRequest = new OrderItemRequest(1L,2);
        CreateOrderRequest createOrderRequest = new CreateOrderRequest(1L,List.of(orderItemRequest));
        OrderResponse response = orderService.createOrder(createOrderRequest);
        assertThat(product.getStockQuantity()).isEqualTo(3);
        assertThat(response.status()).isEqualTo(OrderStatus.CREATED);
        assertThat(response.totalAmount()).isEqualByComparingTo("99.80");
    }
}