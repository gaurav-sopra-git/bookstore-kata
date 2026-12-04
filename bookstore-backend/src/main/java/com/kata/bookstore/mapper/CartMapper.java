package com.kata.bookstore.mapper;

import org.mapstruct.Mapper;

import com.kata.bookstore.dto.CartDto;
import com.kata.bookstore.entity.Cart;

@Mapper(componentModel = "spring")
public interface CartMapper {

	CartDto toCartDto(Cart cart); 
}
