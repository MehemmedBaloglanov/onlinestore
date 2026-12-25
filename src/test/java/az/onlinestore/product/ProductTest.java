package az.onlinestore.product;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    @Test
    void increaseStock_shouldAddQuantity() {
        Product product = createProduct(10);
        product.increaseStock(5);
        assertThat(product.getStockQuantity()).isEqualTo(15);
    }

    @Test
    void increaseStock_shouldThrow_whenQuantityIsZero() {
        Product product = createProduct(10);
        assertThatThrownBy(() -> product.increaseStock(0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void decreaseStock_shouldSubtractQuantity() {
        Product product = createProduct(10);
        product.decreaseStock(3);
        assertThat(product.getStockQuantity()).isEqualTo(7);
    }

    @Test
    void decreaseStock_shouldAllowZeroStock_whenAllItemsAreTaken() {
        Product product = createProduct(10);
        product.decreaseStock(10);
        assertThat(product.getStockQuantity()).isEqualTo(0);
    }

    @Test
    void decreaseStock_shouldThrow_whenStockIsInsufficient() {
        Product product = createProduct(5);
        assertThatThrownBy(() -> product.decreaseStock(6)).isInstanceOf(InsufficientStockException.class);
        assertThat(product.getStockQuantity()).isEqualTo(5);
    }

    @Test
    void decreaseStock_shouldThrow_whenProductIsInactive() {
        Product product = createProduct(10);
        product.deactivate();
        assertThatThrownBy(() -> product.decreaseStock(7)).isInstanceOf(ProductNotAvailableException.class);
        assertThat(product.getStockQuantity()).isEqualTo(10);
    }

    private Product createProduct(int stockQuantity) {
        Category category = new Category("Geyim");
        return new Product("Kişi köynəyi", "Pambıq, ağ rəng, M ölçü", new BigDecimal("49.90"), stockQuantity, category);
    }
}