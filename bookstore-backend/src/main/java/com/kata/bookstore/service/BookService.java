package com.kata.bookstore.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.kata.bookstore.dto.BookResponse;

public interface BookService {
	
	Page<BookResponse> getAllBooks();

	List<BookResponse> findBook(String searchTerm);

	BookResponse getById(String id);
}
