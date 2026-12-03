package com.kata.bookstore.mapper;

import org.mapstruct.Mapper;

import com.kata.bookstore.dto.BookResponse;
import com.kata.bookstore.entity.Book;

@Mapper(componentModel = "spring", uses = BookPriceMapper.class)

public interface BookMapper {

	
	public BookResponse toBookResponse(Book book);
	
}
