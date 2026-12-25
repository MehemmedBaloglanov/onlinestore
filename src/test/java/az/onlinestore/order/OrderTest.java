package az.onlinestore.order;

import az.onlinestore.user.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


class OrderTest {

    @Test
    void pay_shouldChangeStatusToPaid_whenOrderIsCreated() {
        Order order = createOrder();
        order.pay();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void ship_shouldThrow_whenOrderIsNotPaid() {
        Order order = createOrder();
        assertThatThrownBy(order::ship).isInstanceOf(InvalidOrderStatusTransitionException.class);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);
    }

    @Test
    void cancel_shouldChangeStatusToCancelled_whenOrderIsPaid() {
        Order order = createOrder();
        order.pay();
        order.cancel();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void cancel_shouldThrow_whenOrderIsDelivered() {
        Order order = createOrder();
        order.pay();
        order.ship();
        order.deliver();
        assertThatThrownBy(order::cancel).isInstanceOf(InvalidOrderStatusTransitionException.class);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
    }


    private Order createOrder() {
        User user = new User("Mehemmed", "Baloglanov", "mehemmedbaloglanov199@gmail.com");
        return new Order(user);
    }

}