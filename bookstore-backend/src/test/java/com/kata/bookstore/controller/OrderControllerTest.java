package com.kata.bookstore.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.kata.bookstore.configuration.SecurityConfig;
import com.kata.bookstore.dto.OrderDto;
import com.kata.bookstore.dto.OrderItemDto;
import com.kata.bookstore.dto.PlaceOrderRequest;
import com.kata.bookstore.entity.User;
import com.kata.bookstore.enumeration.PaymentProvider;
import com.kata.bookstore.exception.GlobalExceptionHandler;
import com.kata.bookstore.security.CustomUserDetails;
import com.kata.bookstore.security.CustomUserDetailsService;
import com.kata.bookstore.service.OrderService;

@WebMvcTest(OrderController.class)
@Import({ SecurityConfig.class, GlobalExceptionHandler.class })
class OrderControllerTest {

    private static final String USER_EMAIL = "gaurav@example.com";
    private static final UUID ORDER_NUMBER = UUID.fromString("3f3a97a8-9ca2-4bd3-a6a1-4c9c0d48a4f1");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    // SecurityConfig needs this bean to build its DaoAuthenticationProvider.
    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private CustomUserDetails userDetails;
    private OrderDto orderDto;

    @BeforeEach
    void setUp() {
        User userEntity = User.create("Gaurav", USER_EMAIL, "encoded-password");
        userDetails = new CustomUserDetails(userEntity);

        OrderItemDto orderItem = new OrderItemDto(
                "Gaban",
                new BigDecimal("12.50"),
                2,
                new BigDecimal("25.00"));

        orderDto = new OrderDto(
                ORDER_NUMBER.toString(),
                "CONFIRMED",
                new BigDecimal("25.00"),
                "221B Baker Street, London",
                Instant.parse("2026-12-08T10:00:00Z"),
                List.of(orderItem));
    }

    @Test
    void placeOrderShouldReturnCreatedOrder() throws Exception {
        PlaceOrderRequest request = new PlaceOrderRequest("221B Baker Street, London", PaymentProvider.STRIPE);
        when(orderService.placeOrder(USER_EMAIL, request)).thenReturn(orderDto);

        mockMvc.perform(post("/api/orders")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shippingAddress": "221B Baker Street, London",
                                  "paymentProvider": "STRIPE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNumber").value(ORDER_NUMBER.toString()))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.totalAmount").value(25.00))
                .andExpect(jsonPath("$.shippingAddress").value("221B Baker Street, London"))
                .andExpect(jsonPath("$.items[0].bookTitle").value("Gaban"))
                .andExpect(jsonPath("$.items[0].quantity").value(2));

        verify(orderService).placeOrder(USER_EMAIL, request);
    }

    @Test
    void placeOrderShouldReturnBadRequestForInvalidRequest() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shippingAddress": "",
                                  "paymentProvider": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(orderService);
    }

    @Test
    void getOrdersShouldReturnCurrentUsersOrders() throws Exception {
        when(orderService.getOrders(USER_EMAIL)).thenReturn(List.of(orderDto));

        mockMvc.perform(get("/api/orders").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderNumber").value(ORDER_NUMBER.toString()))
                .andExpect(jsonPath("$[0].totalAmount").value(25.00))
                .andExpect(jsonPath("$[0].items[0].bookTitle").value("Gaban"));

        verify(orderService).getOrders(USER_EMAIL);
    }

    @Test
    void getOrderShouldUseUuidPathVariableAndCurrentUsersEmail() throws Exception {
        when(orderService.getOrder(USER_EMAIL, ORDER_NUMBER)).thenReturn(orderDto);

        mockMvc.perform(get("/api/orders/{orderNumber}", ORDER_NUMBER)
                        .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderNumber").value(ORDER_NUMBER.toString()))
                .andExpect(jsonPath("$.shippingAddress").value("221B Baker Street, London"));

        verify(orderService).getOrder(USER_EMAIL, ORDER_NUMBER);
    }

    @Test
    void getOrdersShouldReturnUnauthorizedWhenUserIsNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isUnauthorized());
    }
}
