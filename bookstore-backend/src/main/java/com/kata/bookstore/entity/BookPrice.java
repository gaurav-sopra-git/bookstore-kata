package com.kata.bookstore.entity;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Locale;
import java.util.Objects;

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
@Table(name = "Book_Price", 
uniqueConstraints = @UniqueConstraint(name = "uk_book_currency", columnNames = { "book_id","currency" }))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BookPrice {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 3)
	private String currency;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal price;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "book_id", nullable = false)
	private Book book;

	private BookPrice(Builder builder) {
		this.book = Objects.requireNonNull(builder.book, "Book must not be null");
		this.currency = normalizeCurrency(builder.currency);
		this.price = validatePrice(builder.price);
	}

	private static Builder builder() {
		return new Builder();
	}

	public static BookPrice create(Book book, String currency, BigDecimal price) {
		return builder().book(book).currency(currency).price(price).build();
	}

	public static class Builder {

		private Book book;
		private String currency = "EUR";
		private BigDecimal price;

		private Builder() {
		}

		public Builder book(Book book) {
			this.book = book;
			return this;
		}

		public Builder currency(String currency) {
			this.currency = currency;
			return this;
		}

		public Builder price(BigDecimal price) {
			this.price = price;
			return this;
		}

		public BookPrice build() {
			return new BookPrice(this);
		}
	}

	private static String normalizeCurrency(String currency) {
		Objects.requireNonNull(currency, "Currency must not be null");
		return Currency.getInstance(currency.trim().toUpperCase(Locale.ROOT)).getCurrencyCode();
	}

	private static BigDecimal validatePrice(BigDecimal price) {
		Objects.requireNonNull(price, "Price must not be null");
		if (price.signum() <= 0) {
			throw new IllegalArgumentException("Price must be more than zero");
		}
		if (price.stripTrailingZeros().scale() > 2) {
			throw new IllegalArgumentException("Price cannot have more than two decimal places");
		}
		return price;
	}

}