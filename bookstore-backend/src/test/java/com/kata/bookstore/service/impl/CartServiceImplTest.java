package com.kata.bookstore.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.kata.bookstore.dto.CartDto;
import com.kata.bookstore.entity.Book;
import com.kata.bookstore.entity.Cart;
import com.kata.bookstore.entity.User;
import com.kata.bookstore.mapper.CartMapper;
import com.kata.bookstore.repository.BookRepository;
import com.kata.bookstore.repository.CartRepository;
import com.kata.bookstore.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    private static final String EMAIL = "gaurav@example.com";
    private static final Long BOOK_ID = 10L;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private CartMapper cartMapper;

    @InjectMocks
    private CartServiceImpl cartService;

    private User user;
    private Cart cart;
    private CartDto expectedCartDto;

    @BeforeEach
    void setUp() {
        user = User.create("Gaurav", EMAIL, "encoded-password");
        cart = Cart.createNewCart(user);
        expectedCartDto = new CartDto(java.util.List.of(), 0, BigDecimal.ZERO);
    }

    @Test
    void testGetCart() {
        when(cartRepository.findByUser_Email(EMAIL)).thenReturn(Optional.of(cart));
        when(cartMapper.toCartDto(cart)).thenReturn(expectedCartDto);

        CartDto result = cartService.getCart(EMAIL);

        assertSame(expectedCartDto, result);
        verify(cartRepository).findByUser_Email(EMAIL);
        verify(cartMapper).toCartDto(cart);
        verifyNoInteractions(userRepository);
    }


    @Test
    void addItem_shouldAddBookToCartAndReturnMappedCart() {
        Book book = createBook(5);
        when(cartRepository.findByUser_Email(EMAIL)).thenReturn(Optional.of(cart));
        when(bookRepository.findById(BOOK_ID)).thenReturn(Optional.of(book));
        when(cartMapper.toCartDto(cart)).thenReturn(expectedCartDto);

        CartDto result = cartService.addItem(EMAIL, BOOK_ID, 2);

        assertSame(expectedCartDto, result);
        assertEquals(1, cart.getItems().size());
        assertEquals(2, cart.getItems().get(0).getQuantity());
        assertSame(book, cart.getItems().get(0).getBook());
        verify(bookRepository).findById(BOOK_ID);
        verify(cartMapper).toCartDto(cart);
    }

    @Test
    void testAddItem() {
        Book book = createBook(5);
        when(book.getId()).thenReturn(BOOK_ID);
        cart.addItem(book, 1);
        when(cartRepository.findByUser_Email(EMAIL)).thenReturn(Optional.of(cart));
        when(bookRepository.findById(BOOK_ID)).thenReturn(Optional.of(book));
        when(cartMapper.toCartDto(cart)).thenReturn(expectedCartDto);

        cartService.addItem(EMAIL, BOOK_ID, 2);

        assertEquals(1, cart.getItems().size());
        assertEquals(3, cart.getItems().get(0).getQuantity());
        verify(cartMapper).toCartDto(cart);
    }


    @Test
    void testRemoveItem() {
        Book book = createBook(5);
        when(book.getId()).thenReturn(BOOK_ID);
        cart.addItem(book, 1);
        when(cartRepository.findByUser_Email(EMAIL)).thenReturn(Optional.of(cart));
        when(cartMapper.toCartDto(cart)).thenReturn(expectedCartDto);

        CartDto result = cartService.removeItem(EMAIL, BOOK_ID);

        assertSame(expectedCartDto, result);
        assertTrue(cart.getItems().isEmpty());
        verify(cartMapper).toCartDto(cart);
        verifyNoInteractions(bookRepository, userRepository);
    }


    @Test
    void testUpdateQuantity() {
        Book book = createBook(5);
        when(book.getId()).thenReturn(BOOK_ID);
        cart.addItem(book, 1);
        when(cartRepository.findByUser_Email(EMAIL)).thenReturn(Optional.of(cart));
        when(cartMapper.toCartDto(cart)).thenReturn(expectedCartDto);

        CartDto result = cartService.updateQuantity(EMAIL, BOOK_ID, 3);

        assertSame(expectedCartDto, result);
        assertEquals(3, cart.getItems().get(0).getQuantity());
        verify(cartMapper).toCartDto(cart);
        verifyNoInteractions(bookRepository, userRepository);
    }


    private Book createBook(int stock) {
        Book book = org.mockito.Mockito.mock(Book.class);
        when(book.getStock()).thenReturn(stock);
        return book;
    }
}
