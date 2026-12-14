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
import com.kata.bookstore.entity.Cart;
import com.kata.bookstore.entity.Order;
import com.kata.bookstore.entity.Payment;
import com.kata.bookstore.enumeration.OrderStatus;
import com.kata.bookstore.exception.ResourceNotFoundException;
import com.kata.bookstore.mapper.OrderMapper;
import com.kata.bookstore.repository.CartRepository;
import com.kata.bookstore.repository.OrderRepository;
import com.kata.bookstore.service.OrderService;
import com.kata.bookstore.service.PaymentService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

	private static final String CURRENCY = "EUR";

	private final CartRepository cartRepository;
	private final OrderRepository orderRepository;
	private final PaymentService paymentService;
	private final OrderMapper orderMapper;

	public OrderServiceImpl(CartRepository cartRepository, OrderRepository orderRepository,
			PaymentService paymentService, OrderMapper orderMapper) {
		this.cartRepository = cartRepository;
		this.orderRepository = orderRepository;
		this.paymentService = paymentService;
		this.orderMapper = orderMapper;
	}

	@Override
	@Transactional
	public OrderDto placeOrder(String userEmail, PlaceOrderRequest request) {
		log.info("Placing order for the user {} ", userEmail);
		Cart cart = cartRepository.findByUser_Email(userEmail)
				.orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userEmail));

		Order order = Order.fromCart(cart, request.shippingAddress(), CURRENCY);
		order.reserveStock(); 

		BigDecimal total = order.getTotalAmount();
		PaymentResult result = paymentService
				.initiatePayment(new PaymentRequest(order.getOrderNumber(), total, CURRENCY, request.paymentProvider()));

		order.attachPayment(Payment.create(order, result.provider(), total, CURRENCY));
		order.applyPayment(result.status(), result.providerReference());

		if (order.getStatus() != OrderStatus.PAYMENT_FAILED) {
			cart.clearItems();
		}
		log.info("Order placed");
		return orderMapper.toOrderDto(orderRepository.save(order));
	}

	@Override
	public OrderDto getOrder(String userEmail, UUID orderNumber) {
		Order order = orderRepository.findByOrderNumberAndUser_Email(orderNumber, userEmail)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderNumber));
		log.info("Fetching order for order number {}", orderNumber);
		return orderMapper.toOrderDto(order);
	}

	@Override
	public List<OrderDto> getOrders(String userEmail) {
		log.info("Fetching all the orders for order user {}", userEmail);
		return orderRepository.findAllByUser_EmailOrderByCreatedAtDesc(userEmail).stream()
				.map(orderMapper::toOrderDto).toList();
	}
}
