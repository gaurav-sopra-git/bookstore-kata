package com.kata.bookstore.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.kata.bookstore.dto.OrderDto;
import com.kata.bookstore.dto.PaymentRequest;
import com.kata.bookstore.dto.PaymentResult;
import com.kata.bookstore.dto.PlaceOrderRequest;
import com.kata.bookstore.entity.Book;
import com.kata.bookstore.entity.BookPrice;
import com.kata.bookstore.entity.Cart;
import com.kata.bookstore.entity.Order;
import com.kata.bookstore.entity.User;
import com.kata.bookstore.enumeration.OrderStatus;
import com.kata.bookstore.enumeration.PaymentProvider;
import com.kata.bookstore.enumeration.PaymentStatus;
import com.kata.bookstore.exception.ResourceNotFoundException;
import com.kata.bookstore.mapper.OrderMapper;
import com.kata.bookstore.repository.CartRepository;
import com.kata.bookstore.repository.OrderRepository;
import com.kata.bookstore.service.PaymentService;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    private static final String EMAIL = "gaurav@example.com";
    private static final String SHIPPING_ADDRESS = "12 Park Street, Kolkata";
    private static final BigDecimal UNIT_PRICE = new BigDecimal("12.50");

    @Mock
    private CartRepository cartRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PaymentService paymentService;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private User user;
    private Cart cart;

    @BeforeEach
    void setUp() {
        user = User.create("Gaurav", EMAIL, "encoded-password");
        cart = Cart.createNewCart(user);
    }

    @Test
    void testPlaceOrder() {
        Book book = addBookToCart(2, 5, true);
        when(book.getTitle()).thenReturn("Gaban");
        when(cartRepository.findByUser_Email(EMAIL)).thenReturn(Optional.of(cart));
        when(paymentService.initiatePayment(any(PaymentRequest.class)))
                .thenReturn(new PaymentResult(PaymentProvider.STRIPE, PaymentStatus.SUCCEEDED, "stripe-payment-1"));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderDto expectedDto = orderDto("PLACED");
        when(orderMapper.toOrderDto(any(Order.class))).thenReturn(expectedDto);

        OrderDto result = orderService.placeOrder(EMAIL,
                new PlaceOrderRequest(SHIPPING_ADDRESS, PaymentProvider.STRIPE));

        assertSame(expectedDto, result);
        assertTrue(cart.getItems().isEmpty());
        verify(book).decreaseStock(2);

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());
        Order savedOrder = orderCaptor.getValue();
        assertEquals(OrderStatus.PLACED, savedOrder.getStatus());
        assertEquals(new BigDecimal("25.00"), savedOrder.getTotalAmount());
        assertEquals(SHIPPING_ADDRESS, savedOrder.getShippingAddress());
        assertEquals(PaymentStatus.SUCCEEDED, savedOrder.getPayment().getStatus());
        assertEquals("stripe-payment-1", savedOrder.getPayment().getProviderReferenceId());

        ArgumentCaptor<PaymentRequest> paymentRequestCaptor = ArgumentCaptor.forClass(PaymentRequest.class);
        verify(paymentService).initiatePayment(paymentRequestCaptor.capture());
        assertEquals(new BigDecimal("25.00"), paymentRequestCaptor.getValue().amount());
        assertEquals("EUR", paymentRequestCaptor.getValue().currency());
        assertEquals(PaymentProvider.STRIPE, paymentRequestCaptor.getValue().provider());
        assertEquals(savedOrder.getOrderNumber(), paymentRequestCaptor.getValue().orderNumber());
    }


    @Test
    void getOrder_shouldFindOrderForTheGivenUserAndMapIt() {
        UUID orderNumber = UUID.randomUUID();
        Order order = org.mockito.Mockito.mock(Order.class);
        OrderDto expected = orderDto("PLACED");
        when(orderRepository.findByOrderNumberAndUser_Email(orderNumber, EMAIL)).thenReturn(Optional.of(order));
        when(orderMapper.toOrderDto(order)).thenReturn(expected);

        OrderDto result = orderService.getOrder(EMAIL, orderNumber);

        assertSame(expected, result);
        verify(orderRepository).findByOrderNumberAndUser_Email(orderNumber, EMAIL);
        verify(orderMapper).toOrderDto(order);
    }

    @Test
    void getOrder_whenOrderDoesNotBelongToUserOrDoesNotExist_shouldThrowResourceNotFoundException() {
        UUID orderNumber = UUID.randomUUID();
        when(orderRepository.findByOrderNumberAndUser_Email(orderNumber, EMAIL)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrder(EMAIL, orderNumber));
        verifyNoInteractions(orderMapper);
    }

    @Test
    void getOrders_shouldMapOrdersForTheGivenUserInRepositoryOrder() {
        Order firstOrder = org.mockito.Mockito.mock(Order.class);
        Order secondOrder = org.mockito.Mockito.mock(Order.class);
        OrderDto firstDto = orderDto("PLACED");
        OrderDto secondDto = orderDto("PAYMENT_FAILED");
        when(orderRepository.findAllByUser_EmailOrderByCreatedAtDesc(EMAIL))
                .thenReturn(List.of(firstOrder, secondOrder));
        when(orderMapper.toOrderDto(firstOrder)).thenReturn(firstDto);
        when(orderMapper.toOrderDto(secondOrder)).thenReturn(secondDto);

        List<OrderDto> result = orderService.getOrders(EMAIL);

        assertEquals(List.of(firstDto, secondDto), result);
        verify(orderRepository).findAllByUser_EmailOrderByCreatedAtDesc(EMAIL);
        verify(orderMapper).toOrderDto(firstOrder);
        verify(orderMapper).toOrderDto(secondOrder);
    }

    @Test
    void testGetOrders() {
        when(orderRepository.findAllByUser_EmailOrderByCreatedAtDesc(EMAIL)).thenReturn(List.of());

        List<OrderDto> result = orderService.getOrders(EMAIL);

        assertTrue(result.isEmpty());
    }

    private Book addBookToCart(int quantity, int stock, boolean withEurPrice) {
        Book book = org.mockito.Mockito.mock(Book.class);
        when(book.getStock()).thenReturn(stock);
        if (withEurPrice) {
            when(book.getPrices()).thenReturn(List.of(BookPrice.create(book, "EUR", UNIT_PRICE)));
        }
        cart.addItem(book, quantity);
        return book;
    }

    private OrderDto orderDto(String status) {
        return new OrderDto(UUID.randomUUID().toString(), status, new BigDecimal("25.00"), SHIPPING_ADDRESS,
                Instant.now(), List.of());
    }
}
