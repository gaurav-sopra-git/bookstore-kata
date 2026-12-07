
package com.kata.bookstore.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.mapstruct.Mapper;

import com.kata.bookstore.dto.CartDto;
import com.kata.bookstore.dto.CartItemDto;
import com.kata.bookstore.entity.Cart;
import com.kata.bookstore.entity.CartItem;

@Mapper(componentModel = "spring", uses = CartItemMapper.class)
public interface CartMapper {
    List<CartItemDto> toCartItemDtos(List<CartItem> items);

	default CartDto toCartDto(Cart cart) {
		
		List<CartItemDto> items = toCartItemDtos(cart.getItems());
		int totalItems = items.stream()
				.mapToInt(CartItemDto::quantity)
				.sum();
		
		BigDecimal subtotal = items.stream()
				.map(CartItemDto::lineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		
		return new CartDto(items, totalItems, subtotal);
	}
}
