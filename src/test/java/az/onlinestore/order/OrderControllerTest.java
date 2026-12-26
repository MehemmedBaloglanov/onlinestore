package az.onlinestore.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import static org.assertj.core.api.Assertions.assertThat;


import static org.mockito.Mockito.when;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void getById_shouldReturn404_whenOrderDoesNotExist(){
        when(orderService.getById(999L)).thenThrow(OrderNotFoundException.class);
        assertThat(mvc.get().uri("/api/orders/999")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void getById_shouldReturn400_whenIdIsNotANumber(){
        assertThat(mvc.get().uri("/api/orders/abc")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void unknownUrl_shouldReturn404(){
        assertThat(mvc.get().uri("/api/salam")).hasStatus(HttpStatus.NOT_FOUND);
    }
}