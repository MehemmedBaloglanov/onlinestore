package az.onlinestore;

import az.onlinestore.order.*;
import az.onlinestore.product.*;
import az.onlinestore.user.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Slf4j
@Profile("dev")
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserService userService;
    private final OrderService orderService;

    public DataInitializer(CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           UserService userService,
                           OrderService orderService) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.userService = userService;
        this.orderService = orderService;
    }

    @Override
    public void run(String... args) throws Exception {

        if (productRepository.count() > 0) {
            log.info("Seed data already exists, skipping");
            return;
        }
        UserResponse userResponse = userService.register(new RegisterUserRequest("Nofel", "Ehmedov", "nofelehmedov@gmail.com"));

        Category category = new Category("Elektronika");
        categoryRepository.save(category);

        Product iPhone = new Product("iPhone 15 128GB",
                "Apple smartfonu, 6.1 düym ekran, 128GB yaddaş",
                new BigDecimal("2199.99"),
                10, category);
        productRepository.save(iPhone);

        Product samsung = new Product("Samsung Galaxy S24",
                "Samsung smartfonu, 6.2 düym ekran, 256GB yaddaş",
                new BigDecimal("1899.50"),
                15,
                category);
        productRepository.save(samsung);

        CreateOrderRequest request = new CreateOrderRequest(
                userResponse.id(),
                List.of(
                        new OrderItemRequest(iPhone.getId(), 5),
                        new OrderItemRequest(samsung.getId(), 2)
                )
        );

        orderService.createOrder(request);
    }
}
