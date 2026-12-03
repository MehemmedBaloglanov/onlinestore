package az.onlinestore;

import az.onlinestore.order.*;
import az.onlinestore.product.*;
import az.onlinestore.user.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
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

        CreateOrderRequest request = new CreateOrderRequest(userResponse.id(), List.of(new OrderItemRequest(iPhone.getId(), 5),
                new OrderItemRequest(samsung.getId(), 2)));

        OrderResponse orderResponse = orderService.createOrder(request);
        System.out.println(orderResponse.totalAmount());

        // Test 4: rollback — Samsung kifayətdir, iPhone yox
        CreateOrderRequest badRequest = new CreateOrderRequest(
                userResponse.id(),
                List.of(
                        new OrderItemRequest(samsung.getId(), 1),
                        new OrderItemRequest(iPhone.getId(), 100)
                )
        );

        try {
            orderService.createOrder(badRequest);
        } catch (InsufficientStockException e) {
            System.out.println(e.getMessage());
        }

        Product samsungAfter = productRepository.findById(samsung.getId())
                .orElseThrow(() -> new ProductNotFoundException(samsung.getId()));
        System.out.println("Samsung stock after failed order: " + samsungAfter.getStockQuantity());

        Product iPhoneAfter = productRepository.findById(iPhone.getId()).orElseThrow(() -> new ProductNotFoundException(iPhone.getId()));
        System.out.println("iPhone stock after order: " + iPhoneAfter.getStockQuantity());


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
