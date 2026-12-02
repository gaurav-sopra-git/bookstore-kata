package com.kata.bookstore.controller;

import java.util.List;

import org.springdoc.core.converters.models.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kata.bookstore.dto.BookResponse;
import com.kata.bookstore.service.BookService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/books")
public class BookController {
	
	private BookService bookService;
	
	public BookController(BookService bookService) {
		this.bookService = bookService;
	}
	
	
	@GetMapping
	public Page<BookResponse> getAllBooks(@PageableDefault(size = 20, sort = "title") Pageable pageable) {
		return bookService.getAllBooks();
	}
	
	
	@GetMapping("/search")
	public List<BookResponse> searchBook(@RequestParam String searchTerm) {
		return bookService.findBook(searchTerm);
	}
	
	@GetMapping("/{id}")
	public BookResponse getById(@PathVariable String id) {
		return bookService.getById(id);
	}

}
