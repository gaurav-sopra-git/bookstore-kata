package com.kata.bookstore.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.kata.bookstore.dto.BookResponse;
import com.kata.bookstore.service.BookService;

@Service
public class BookServiceImpl implements BookService {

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
		return null;
	}


}
