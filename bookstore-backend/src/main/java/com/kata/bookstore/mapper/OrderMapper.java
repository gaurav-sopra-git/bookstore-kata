package com.kata.bookstore.mapper;

import org.mapstruct.Mapper;

import com.kata.bookstore.dto.OrderDto;
import com.kata.bookstore.entity.Order;

@Mapper(componentModel = "spring", uses = OrderItemMapper.class)
public interface OrderMapper {
    OrderDto toOrderDto(Order order);
}
