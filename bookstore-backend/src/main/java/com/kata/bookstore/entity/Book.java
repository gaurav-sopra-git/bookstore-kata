package com.kata.bookstore.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal price;
	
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

}
