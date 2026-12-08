package com.workshop.orderservice.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.workshop.orderservice.discount.VolumeDiscountPolicy;
import com.workshop.orderservice.repository.InMemoryOrderRepository;
import com.workshop.orderservice.service.OrderService;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class OrderControllerTest {

    private final OrderService orderService = new OrderService(
            new InMemoryOrderRepository(), new VolumeDiscountPolicy(), Clock.systemUTC());

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new OrderController(orderService))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();

    @Test
    void createsOrderAndReturnsPricing() throws Exception {
        String body =
                """
                {
                  "customerId": "cust-1",
                  "items": [{"sku": "SKU-1", "quantity": 4, "unitPriceCents": 15000}],
                  "couponCode": "WORKSHOP10"
                }
                """;

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotalCents").value(60000))
                .andExpect(jsonPath("$.discountCents").value(7000))
                .andExpect(jsonPath("$.totalCents").value(53000));
    }

    @Test
    void rejectsOrderWithoutItems() throws Exception {
        String body = """
                {"customerId": "cust-1", "items": []}
                """;

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }
}
