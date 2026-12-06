package com.kata.bookstore.entity;

import java.math.BigDecimal;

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
@Getter
@Table(name = "Book_Price" ,  
uniqueConstraints = @UniqueConstraint(
        name = "uk_book_currency",
        columnNames = {"book_id", "currency"}
    ))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BookPrice {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, length = 3)
	private String currency = "EUR";
	
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal price;
	
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "book_id", nullable = false)
	private Book book;
	
	public static BookPrice create(Book book, String currency, BigDecimal price) {
		if(book == null || currency ==null || price == null) {
			throw new IllegalArgumentException("Book, currency and Price cannot null");
		}
		if(price.signum() <= 0) {
			throw new IllegalArgumentException("Price must be more than zero");
		}
		BookPrice bookPrice = new BookPrice();
		bookPrice.book = book;
		bookPrice.currency = currency;
		bookPrice.price = price;
		return bookPrice;
		
	}

}
