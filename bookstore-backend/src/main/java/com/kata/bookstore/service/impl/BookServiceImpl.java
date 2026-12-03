package com.kata.bookstore.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.kata.bookstore.dto.BookResponse;
import com.kata.bookstore.entity.Book;
import com.kata.bookstore.exception.ResourceNotFoundException;
import com.kata.bookstore.mapper.BookMapper;
import com.kata.bookstore.repository.BookRepository;
import com.kata.bookstore.service.BookService;

@Service
public class BookServiceImpl implements BookService {
	
	private BookRepository bookRepo;
	private BookMapper mapper;
	
	public BookServiceImpl(BookRepository bookRepo, BookMapper mapper) {
		this.bookRepo = bookRepo;
		this.mapper = mapper;
	}

	@Override
	public Page<BookResponse> getAllBooks() {
		return null;
	}

	@Override
	public List<BookResponse> findBook(String searchTerm) {
		return null;
	}

	@Override
	public BookResponse getById(String id) {
		Book bookEntity = bookRepo.findById(Long.valueOf(id))
				.orElseThrow(() -> new ResourceNotFoundException("No book with the this id {}"+ id));
		return mapper.toBookResponse(bookEntity);
	}


}
