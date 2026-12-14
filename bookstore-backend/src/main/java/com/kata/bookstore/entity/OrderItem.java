package com.kata.bookstore.entity;

import java.math.BigDecimal;

import com.kata.bookstore.exception.BusinessException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "Order_Items",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_order_book",
        columnNames = {"order_id", "book_id"}
    )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false, length = 200)
    private String bookTitle;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, length = 3)
    private String currency = "EUR";

    @Column(nullable = false)
    private int quantity;

    public static OrderItem create(Book book, BigDecimal unitPrice, String currency, int quantity) {
        if (book == null || unitPrice == null || currency == null || currency.isBlank() || quantity <= 0) {
            throw new BusinessException("Valid book, price, currency and quantity are required");
        }
        if (unitPrice.signum() <= 0) {
            throw new BusinessException("Unit price must be more than zero");
        }

        OrderItem item = new OrderItem();
        item.book = book;
        item.bookTitle = book.getTitle();
        item.unitPrice = unitPrice;
        item.currency = currency;
        item.quantity = quantity;
        return item;
    }

	    public void attachTo(Order order) {
	        if (order == null || this.order != null) {
	            throw new BusinessException("Order item must be attached to one order only");
	        }
	        this.order = order;
	    }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}