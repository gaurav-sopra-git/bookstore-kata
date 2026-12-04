package com.kata.bookstore.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.kata.bookstore.dto.BookResponseDto;

public interface BookService {
	
	Page<BookResponseDto> getAllBooks(Pageable pageable);

	List<BookResponseDto> findBook(String searchTerm);

	BookResponseDto getById(String id);
}
