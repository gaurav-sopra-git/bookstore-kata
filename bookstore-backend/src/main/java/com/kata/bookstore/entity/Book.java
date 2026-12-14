package com.kata.bookstore.entity;

import java.util.ArrayList;
import java.util.List;

import com.kata.bookstore.exception.BusinessException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Books")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book {
	
	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Version
	private int version;

	@OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<BookPrice> prices = new ArrayList<BookPrice>();
	
	@Column(nullable = false, length = 200)
	private String title;
	
	@Column(nullable = false, length = 200)
	private String author;
	
	@Column(length = 2000)
	private String description;
	
	@Column(length = 500)
	private String imageUrl;
	
	@Column(nullable = false)
	private int stock;
	
	public List<BookPrice> getPrices(){
		return List.copyOf(prices);
	}
	

	public BookPrice price(String currency) {
		return prices.stream()
				.filter(price -> price.getCurrency().equals(currency))
				.findFirst()
				.orElseThrow(() -> new BusinessException(currency + " price is missing for book: " + id));
	}

	public void decreaseStock(int quantity) {
		if (quantity <= 0) {
			throw new BusinessException("Quantity must be more than zero");
		}
		ensureInStock(quantity);
		stock -= quantity;
	}
	
	public void increaseStock(int quantity) {
		if (quantity <=0) {
			throw new BusinessException("Quantity must be more than zero");
		}
		
		stock += quantity;
	}
	
	public void ensureInStock(long requestedQuantity) {
		if (requestedQuantity <= stock) {
			return;
		}
		if (stock <= 0) {
			throw new BusinessException("'" + title + "' is out of stock");
		}
		throw new BusinessException("Only " + stock + " in stock for '" + title + "'");
	}

}
