package com.workshop.orderservice.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.workshop.orderservice.discount.DiscountPolicy;
import com.workshop.orderservice.repository.InMemoryOrderRepository;
import com.workshop.orderservice.service.OrderService;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Task 2 (see README): order cancellation is not built yet.
 *
 * <p>Deliberately driven through HTTP only, so these tests do not depend on the discount
 * calculation of task 1 (a no-op {@link DiscountPolicy} is used here).
 */
class OrderCancellationTest {

    private static final DiscountPolicy NO_DISCOUNT = (subtotalCents, couponCode) -> 0L;

    private final OrderService orderService =
            new OrderService(new InMemoryOrderRepository(), NO_DISCOUNT, Clock.systemUTC());

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new OrderController(orderService))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();

    @Test
    void newOrderStartsInNewStatus() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody("cust-1")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"));
    }

    @Test
    void cancellingAnOrderMarksItCancelled() throws Exception {
        String id = createOrder("cust-2");

        mockMvc.perform(post("/api/orders/{id}/cancel", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(get("/api/orders/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void cancellingTwiceIsRejected() throws Exception {
        String id = createOrder("cust-3");

        mockMvc.perform(post("/api/orders/{id}/cancel", id)).andExpect(status().isOk());

        mockMvc.perform(post("/api/orders/{id}/cancel", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void cancellingUnknownOrderReturnsNotFound() throws Exception {
        mockMvc.perform(post("/api/orders/{id}/cancel", "does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    private String createOrder(String customerId) throws Exception {
        String response = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody(customerId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(response, "$.id");
    }

    private static String orderBody(String customerId) {
        return """
                {
                  "customerId": "%s",
                  "items": [{"sku": "SKU-1", "quantity": 1, "unitPriceCents": 2500}]
                }
                """
                .formatted(customerId);
    }
}
