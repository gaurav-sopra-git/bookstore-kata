package com.kata.bookstore.mapper;

import org.mapstruct.Mapper;

import com.kata.bookstore.dto.BookPriceDto;
import com.kata.bookstore.entity.BookPrice;

@Mapper(componentModel = "spring")
public interface BookPriceMapper {

	public BookPriceDto toBookPriceDto(BookPrice price);

}
