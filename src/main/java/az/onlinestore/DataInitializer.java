package az.onlinestore;

import az.onlinestore.order.Order;
import az.onlinestore.order.OrderRepository;
import az.onlinestore.product.Category;
import az.onlinestore.product.CategoryRepository;
import az.onlinestore.product.Product;
import az.onlinestore.product.ProductRepository;
import az.onlinestore.user.User;
import az.onlinestore.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public DataInitializer(UserRepository userRepository,
                                  CategoryRepository categoryRepository,
                                  ProductRepository productRepository,
                                  OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        User user = new User("Mehemmed", "Baloglanov", "mehemmedbaloglanov200@gmail.com");
        userRepository.save(user);

        Category category = new Category("Elektronika");
        categoryRepository.save(category);

        Product iPhone = new Product("iPhone 15 128GB",
                "Apple smartfonu, 6.1 düym ekran, 128GB yaddaş",
                BigDecimal.valueOf(2199.99),
                10, category);
        productRepository.save(iPhone);

        Product samsung = new Product("Samsung Galaxy S24",
                "Samsung smartfonu, 6.2 düym ekran, 256GB yaddaş",
                BigDecimal.valueOf(1899.50),
                15,
                category);
        productRepository.save(samsung);

        Order order = new Order(user);
        order.addItem(5, iPhone);
        order.addItem(2, samsung);
        orderRepository.save(order);

        System.out.println(order.getTotalAmount());
    }
}
