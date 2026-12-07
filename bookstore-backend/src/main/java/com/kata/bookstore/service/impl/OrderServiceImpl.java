package com.kata.bookstore.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kata.bookstore.dto.OrderDto;
import com.kata.bookstore.dto.PaymentRequest;
import com.kata.bookstore.dto.PaymentResult;
import com.kata.bookstore.dto.PlaceOrderRequest;
import com.kata.bookstore.entity.Book;
import com.kata.bookstore.entity.BookPrice;
import com.kata.bookstore.entity.Cart;
import com.kata.bookstore.entity.CartItem;
import com.kata.bookstore.entity.Order;
import com.kata.bookstore.entity.OrderItem;
import com.kata.bookstore.entity.Payment;
import com.kata.bookstore.enumeration.PaymentStatus;
import com.kata.bookstore.exception.BusinessException;
import com.kata.bookstore.exception.ResourceNotFoundException;
import com.kata.bookstore.mapper.OrderMapper;
import com.kata.bookstore.repository.CartRepository;
import com.kata.bookstore.repository.OrderRepository;
import com.kata.bookstore.service.OrderService;
import com.kata.bookstore.service.PaymentService;

@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private static final String CURRENCY = "EUR";

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final PaymentService paymentService;
    private final OrderMapper orderMapper;

    public OrderServiceImpl(CartRepository cartRepository, OrderRepository orderRepository, PaymentService paymentService,
            OrderMapper orderMapper) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.paymentService = paymentService;
        this.orderMapper = orderMapper;
    }

    @Override
    @Transactional
    public OrderDto placeOrder(String userEmail, PlaceOrderRequest request) {
        if (request == null || request.paymentProvider() == null
                || request.shippingAddress() == null || request.shippingAddress().isBlank()) {
            throw new BusinessException("Shipping address and payment provider are required");
        }

        Cart cart = cartRepository.findByUser_Email(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userEmail));

        if (cart.getItems().isEmpty()) {
            throw new BusinessException("Cannot place an order with an empty cart");
        }

        Order order = Order.create(cart.getUser(), request.shippingAddress());

        for (CartItem cartItem : cart.getItems()) {
            Book book = cartItem.getBook();
            int quantity = cartItem.getQuantity();

            if (book.getStock() < quantity) {
                throw new BusinessException("Insufficient stock for book: " + book.getTitle());
            }

            BookPrice bookPrice = book.getPrices().stream()
                    .filter(price -> CURRENCY.equals(price.getCurrency()))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException("EUR price is missing for book: " + book.getId()));

            order.addItem(OrderItem.create(book, bookPrice.getPrice(), CURRENCY, quantity));
        }

        BigDecimal totalAmount = order.getTotalAmount();
        PaymentRequest paymentRequest = new PaymentRequest(
                order.getOrderNumber(), totalAmount, CURRENCY, request.paymentProvider());
        PaymentResult paymentResult = paymentService.initiatePayment(paymentRequest);

        if (paymentResult == null || paymentResult.provider() != request.paymentProvider()
                || paymentResult.status() == null) {
            throw new BusinessException("Payment strategy returned an invalid result");
        }

        Payment payment = Payment.create(
                order, paymentResult.provider(), totalAmount, CURRENCY);
        order.attachPayment(payment);

        if (paymentResult.status() == PaymentStatus.SUCCEEDED) {
            order.confirmPayment(paymentResult.providerReference());
            for (CartItem cartItem : cart.getItems()) {
                cartItem.getBook().decreaseStock(cartItem.getQuantity());
            }
            cart.clearItems();
        } else if (paymentResult.status() == PaymentStatus.FAILED) {
            order.failPayment(paymentResult.providerReference());
        }

        Order savedOrder = orderRepository.save(order);
        return orderMapper.toOrderDto(savedOrder);
    }

    @Override
    public OrderDto getOrder(String userEmail, UUID orderNumber) {
        Order order = orderRepository.findByOrderNumberAndUser_Email(orderNumber, userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderNumber));
        return orderMapper.toOrderDto(order);
    }

    @Override
    public List<OrderDto> getOrders(String userEmail) {
        return orderRepository.findAllByUser_EmailOrderByCreatedAtDesc( userEmail)
                .stream()
                .map(orderMapper::toOrderDto)
                .toList();
    }
}
