package com.kata.bookstore.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kata.bookstore.dto.BookResponseDto;
import com.kata.bookstore.entity.Book;
import com.kata.bookstore.exception.ResourceNotFoundException;
import com.kata.bookstore.mapper.BookMapper;
import com.kata.bookstore.repository.BookRepository;
import com.kata.bookstore.service.BookService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {
	
	private BookRepository bookRepo;
	private BookMapper mapper;
	
	public BookServiceImpl(BookRepository bookRepo, BookMapper mapper) {
		this.bookRepo = bookRepo;
		this.mapper = mapper;
	}

	@Override
	public Page<BookResponseDto> getAllBooks(Pageable pageable) {
		Page<BookResponseDto> allBooks = bookRepo.findAll(pageable)
				.map(mapper::toBookResponse);
		return allBooks;
	}

	@Override
	public List<BookResponseDto> findBook(String searchTerm) {
		if (searchTerm == null || searchTerm.isBlank())
			throw new IllegalArgumentException("searchText must not be blank");
		log.info("Searching books with search input text {}", searchTerm);
		return bookRepo.searchBook(searchTerm.trim())
				.stream()
				.map(mapper::toBookResponse)
				.toList();
	}

	@Override
	public BookResponseDto getById(String id) {
		Book bookEntity = bookRepo.findById(Long.valueOf(id))
				.orElseThrow(() -> new ResourceNotFoundException("No book with the this id {}"+ id));
		log.info("Fetching book by ID {}", id);
		return mapper.toBookResponse(bookEntity);
	}


}
