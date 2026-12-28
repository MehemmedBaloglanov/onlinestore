package az.onlinestore.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void getById_shouldReturn404_whenOrderDoesNotExist() {
        when(orderService.getById(999L)).thenThrow(OrderNotFoundException.class);
        assertThat(mvc.get().uri("/api/orders/999")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void getById_shouldReturn400_whenIdIsNotANumber() {
        assertThat(mvc.get().uri("/api/orders/abc")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void unknownUrl_shouldReturn404() {
        assertThat(mvc.get().uri("/api/salam")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void createOrder_shouldReturn400_whenItemsAreEmpty() {
        assertThat(mvc.post().uri("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "userId": 1,
                             "items": []
                         }
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void createOrder_shouldReturn201_whenRequestIsValid() {

        OrderResponse response = new OrderResponse(
                1L,
                1L,
                OrderStatus.CREATED,
                new BigDecimal("99.80"),
                LocalDateTime.now(),
                List.of()
        );
        when(orderService.createOrder(any())).thenReturn(response);
        assertThat(mvc.post().uri("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "userId": 1,
                             "items": [
                             { "productId": 1, "quantity": 2 }
                             ]
                         }
                        """))
                .hasStatus(HttpStatus.CREATED);
    }

    @Test
    void delete_shouldReturn405_whenMethodIsNotSupported() {
        assertThat(mvc.delete().uri("/api/orders/1")).hasStatus(HttpStatus.METHOD_NOT_ALLOWED);
    }
}