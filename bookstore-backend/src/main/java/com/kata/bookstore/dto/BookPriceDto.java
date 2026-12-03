package com.kata.bookstore.dto;

import java.math.BigDecimal;

public record BookPriceDto(BigDecimal price, String currency) {

}
