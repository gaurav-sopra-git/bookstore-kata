package com.kata.bookstore.mapper;

import com.kata.bookstore.dto.OrderItemDto;
import com.kata.bookstore.entity.OrderItem;

public interface OrderItemMapper {
 
	OrderItemDto toOrderItemDto(OrderItem item);
}
