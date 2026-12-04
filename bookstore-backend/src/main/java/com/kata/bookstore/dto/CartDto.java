package com.kata.bookstore.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartDto(String cartToken, List<CartItemDto> items, int totalItems, BigDecimal subtotal) {

}
