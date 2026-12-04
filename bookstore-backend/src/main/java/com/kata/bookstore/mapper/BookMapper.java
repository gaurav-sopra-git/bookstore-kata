package com.kata.bookstore.mapper;

import org.mapstruct.Mapper;

import com.kata.bookstore.dto.BookResponseDto;
import com.kata.bookstore.entity.Book;

@Mapper(componentModel = "spring", uses = BookPriceMapper.class)

public interface BookMapper {

	
	public BookResponseDto toBookResponse(Book book);
	
}
