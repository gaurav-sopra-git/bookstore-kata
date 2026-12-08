
package com.kata.bookstore.mapper;

import java.math.BigDecimal;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kata.bookstore.dto.CartItemDto;
import com.kata.bookstore.entity.CartItem;
import com.kata.bookstore.exception.BusinessException;

@Mapper(componentModel = "spring")
public interface CartItemMapper {

    @Mapping(target = "bookId", source = "book.id")
    @Mapping(target = "title", source = "book.title")
    @Mapping(target = "author", source = "book.author")
    @Mapping(target = "imageUrl", source = "book.imageUrl")
    @Mapping(target = "stock", source = "book.stock")
    @Mapping(target = "unitPrice", expression = "java(getEurPrice(item))")
    @Mapping(target = "lineTotal", expression = "java(getEurPrice(item).multiply(BigDecimal.valueOf(item.getQuantity())))")
    CartItemDto toCartItemDto(CartItem item);
    
    default BigDecimal getEurPrice(CartItem item) {
        return item.getBook().getPrices().stream()
                .filter(price -> "EUR".equals(price.getCurrency()))
                .findFirst()
                .orElseThrow(() ->
                        new BusinessException("EUR price is missing for book: "
                                + item.getBook().getId()))
                .getPrice();
    }
}
