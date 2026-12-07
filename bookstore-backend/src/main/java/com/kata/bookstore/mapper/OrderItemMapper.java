package com.kata.bookstore.mapper;

import org.mapstruct.Mapper;

import com.kata.bookstore.dto.OrderItemDto;
import com.kata.bookstore.entity.OrderItem;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {
 
	OrderItemDto toOrderItemDto(OrderItem item);
}
