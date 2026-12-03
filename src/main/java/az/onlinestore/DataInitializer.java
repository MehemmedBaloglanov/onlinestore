package az.onlinestore;

import az.onlinestore.order.Order;
import az.onlinestore.order.OrderRepository;
import az.onlinestore.product.Category;
import az.onlinestore.product.CategoryRepository;
import az.onlinestore.product.Product;
import az.onlinestore.product.ProductRepository;
import az.onlinestore.user.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           OrderRepository orderRepository,
                           UserService userService) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) throws Exception {

        UserResponse userResponse = userService.register("Nofel", "Ehmedov", "nofel.ehmedov@cybernet.az");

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


        User user = userRepository.findById(userResponse.id()).orElseThrow(
                () -> new UserNotFoundException(userResponse.id()));

        Order order = new Order(user);
        order.addItem(5, iPhone);
        order.addItem(2, samsung);
        orderRepository.save(order);

        System.out.println(order.getTotalAmount());


        // Test 1: eyni email ilə ikinci qeydiyyat
        try {
            userService.register("Nofel", "Ehmedov", "nofel.ehmedov@cybernet.az");
        } catch (EmailAlreadyRegisteredException e) {
            System.out.println(e.getMessage());
        }

        // Test 2: mövcud olmayan istifadəçi
        try {
            userService.getById(999L);
        } catch (UserNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }
}
