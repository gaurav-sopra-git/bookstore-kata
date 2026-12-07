package com.kata.bookstore.entity;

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
@Table(name = "Cart_Items", uniqueConstraints = @UniqueConstraint(
		columnNames = {"cart_id", "book_id"}, name = "uk_cart_book"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class CartItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cart_id", nullable = false)
	private Cart cart;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "book_id", nullable = false)
	private Book book;
	
	@Column(nullable = false)
	private int quantity;
	
	
	public static CartItem createItem(int quantity, Book book, Cart cart) {
        if (quantity <= 0 || book == null || cart == null) {
            throw new BusinessException("A valid book, cart and positive quantity are required");
        }

        CartItem item = new CartItem();
        item.quantity = quantity;
        item.book = book;
        item.cart = cart;
        return item;
    }

    public void increaseQuantity(int quantity) {
        if (quantity <= 0) {
            throw new BusinessException("Quantity must be more than zero");
        }
        this.quantity = Math.addExact(this.quantity, quantity);
    }

    public void updateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new BusinessException("Quantity must be more than zero");
        }
        this.quantity = quantity;
    }		
	
	
	
}
