package com.kata.bookstore.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.kata.bookstore.enumeration.OrderStatus;
import com.kata.bookstore.enumeration.PaymentStatus;
import com.kata.bookstore.exception.BusinessException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, unique = true, updatable = false, length = 50)
    private UUID orderNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    @Column(nullable = false, length = 500)
    private String shippingAddress;
    
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = false)
    private Payment payment;

    @Column(nullable = false)
    private Instant createdAt;

   

    public static Order fromCart(Cart cart, String shippingAddress, String currency) {
        if (cart == null || cart.getItems().isEmpty()) {
            throw new BusinessException("Cannot place an order with an empty cart");
        }

        Order order = create(cart.getUser(), shippingAddress);
        for (CartItem cartItem : cart.getItems()) {
            Book book = cartItem.getBook();
            order.addItem(OrderItem.create(book, book.price(currency).getPrice(), currency, cartItem.getQuantity()));
        }
        return order;
    }

    
    private static Order create(User user, String shippingAddress) {
        if (user == null || shippingAddress == null || shippingAddress.isBlank()) {
            throw new BusinessException("User and shipping address are required");
        }

        Order order = new Order();
        order.orderNumber = UUID.randomUUID();
        order.user = user;
        order.shippingAddress = shippingAddress.trim();
        order.status = OrderStatus.PENDING_PAYMENT;
        order.createdAt = Instant.now();
        return order;
    }
    
    
    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public void addItem(OrderItem item) {
        if (item == null) {
            throw new BusinessException("Order item cannot be null");
        }
        item.attachTo(this);
        items.add(item);
    }

    public void attachPayment(Payment payment) {
        if (payment == null || this.payment != null) {
            throw new BusinessException("A valid payment must be supplied only once");
        }
        if (payment.getOrder() != this) {
            throw new BusinessException("Payment belongs to a different order");
        }
        this.payment = payment;
    }

    public BigDecimal getTotalAmount() {
        return items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    
    public void reserveStock() {
        items.forEach(item -> item.getBook().decreaseStock(item.getQuantity()));
    }


    private void releaseStock() {
        items.forEach(item -> item.getBook().increaseStock(item.getQuantity()));
    }

    public void applyPayment(PaymentStatus paymentStatus, String providerReference) {
        switch (paymentStatus) {
            case SUCCEEDED -> confirmPayment(providerReference);
            case FAILED -> failPayment(providerReference);
            default -> { } 
        }
    }

    public void confirmPayment(String providerReference) {
        if (payment == null) {
            throw new BusinessException("Payment record is missing");
        }
        payment.markSucceeded(providerReference);
        this.status = OrderStatus.PLACED;
    }

    public void failPayment(String providerReference) {
        if (payment == null) {
            throw new BusinessException("Payment record is missing");
        }
        payment.markFailed(providerReference);
        this.status = OrderStatus.PAYMENT_FAILED;
        releaseStock(); 
    }
}