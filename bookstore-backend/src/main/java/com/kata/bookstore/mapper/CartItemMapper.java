package com.kata.bookstore.mapper;

import org.mapstruct.Mapper;

import com.kata.bookstore.dto.CartItemDto;
import com.kata.bookstore.entity.CartItem;

@Mapper(componentModel = "spring")
public interface CartItemMapper {

	CartItemDto toCartItemDto(CartItem item);
}
