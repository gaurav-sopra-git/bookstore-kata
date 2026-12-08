package com.kata.bookstore.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.kata.bookstore.configuration.SecurityConfig;
import com.kata.bookstore.dto.CartDto;
import com.kata.bookstore.dto.CartItemDto;
import com.kata.bookstore.entity.User;
import com.kata.bookstore.exception.GlobalExceptionHandler;
import com.kata.bookstore.security.CustomUserDetails;
import com.kata.bookstore.security.CustomUserDetailsService;
import com.kata.bookstore.service.CartService;

@WebMvcTest(CartController.class)
@Import({ SecurityConfig.class, GlobalExceptionHandler.class })
class CartControllerTest {

    private static final String USER_EMAIL = "gaurav@example.com";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CartService cartService;

    // SecurityConfig needs this bean to build its DaoAuthenticationProvider.
    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private CustomUserDetails userDetails;
    private CartDto cartDto;

    @BeforeEach
    void setUp() {
        User userEntity = User.create("Gaurav", USER_EMAIL, "encoded-password");
        userDetails = new CustomUserDetails(userEntity);

        CartItemDto cartItem = new CartItemDto(
                101L,
                1L,
                "Gaban",
                "Prem Chand",
                "gaban.jpg",
                2,
                10,
                new BigDecimal("12.50"),
                new BigDecimal("25.00"));

        cartDto = new CartDto(List.of(cartItem), 2, new BigDecimal("25.00"));
    }

    @Test
    void getCartShouldReturnCurrentUsersCart() throws Exception {
        when(cartService.getCart(USER_EMAIL)).thenReturn(cartDto);

        mockMvc.perform(get("/api/cart").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.subtotal").value(25.00))
                .andExpect(jsonPath("$.items[0].bookId").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Gaban"))
                .andExpect(jsonPath("$.items[0].author").value("Prem Chand"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].lineTotal").value(25.00));

        verify(cartService).getCart(USER_EMAIL);
    }

    @Test
    void addItemShouldReturnUpdatedCart() throws Exception {
        when(cartService.addItem(USER_EMAIL, 1L, 2)).thenReturn(cartDto);

        mockMvc.perform(post("/api/cart/add")
                        .with(user(userDetails))
                        .with(csrf())
                        .param("bookId", "1")
                        .param("quantity", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].title").value("Gaban"))
                .andExpect(jsonPath("$.items[0].quantity").value(2));

        verify(cartService).addItem(USER_EMAIL, 1L, 2);
    }

    @Test
    void removeItemShouldReturnUpdatedCart() throws Exception {
        when(cartService.removeItem(USER_EMAIL, 1L)).thenReturn(new CartDto(List.of(), 0, BigDecimal.ZERO));

        mockMvc.perform(delete("/api/cart/items/{bookId}", 1L)
                        .with(user(userDetails))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.totalItems").value(0))
                .andExpect(jsonPath("$.subtotal").value(0));

        verify(cartService).removeItem(USER_EMAIL, 1L);
    }

    @Test
    void updateQuantityShouldReturnUpdatedCart() throws Exception {
        CartItemDto updatedItem = new CartItemDto(
                101L, 1L, "Gaban", "Prem Chand", "gaban.jpg", 3, 10,
                new BigDecimal("12.50"), new BigDecimal("37.50"));
        CartDto updatedCart = new CartDto(List.of(updatedItem), 3, new BigDecimal("37.50"));
        when(cartService.updateQuantity(USER_EMAIL, 1L, 3)).thenReturn(updatedCart);

        mockMvc.perform(patch("/api/cart/items/{bookId}", 1L)
                        .with(user(userDetails))
                        .with(csrf())
                        .param("quantity", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(3))
                .andExpect(jsonPath("$.items[0].lineTotal").value(37.50))
                .andExpect(jsonPath("$.subtotal").value(37.50));

        verify(cartService).updateQuantity(USER_EMAIL, 1L, 3);
    }

    @Test
    void getCartShouldReturnUnauthorizedWhenUserIsNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/cart"))
                .andExpect(status().isUnauthorized());
    }
}
