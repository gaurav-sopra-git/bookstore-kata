package com.kata.bookstore.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kata.bookstore.dto.CartDto;
import com.kata.bookstore.entity.Book;
import com.kata.bookstore.entity.Cart;
import com.kata.bookstore.entity.User;
import com.kata.bookstore.exception.ResourceNotFoundException;
import com.kata.bookstore.mapper.CartMapper;
import com.kata.bookstore.repository.BookRepository;
import com.kata.bookstore.repository.CartRepository;
import com.kata.bookstore.repository.UserRepository;
import com.kata.bookstore.service.CartService;

@Service
@Transactional(readOnly = true)
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final CartMapper cartMapper;

    public CartServiceImpl(CartRepository cartRepository, UserRepository userRepository, BookRepository bookRepository,
            CartMapper cartMapper) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.cartMapper = cartMapper;
    }

    @Override
    @Transactional
    public CartDto getCart(String userEmail) {
        return cartMapper.toCartDto(getOrCreateCart(userEmail));
    }

    @Override
    @Transactional
    public CartDto addItem(String userEmail, Long bookId, int quantity) {
        Cart cart = getOrCreateCart(userEmail);
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));
        cart.addItem(book, quantity);
        return cartMapper.toCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto removeItem(String userEmail, Long bookId) {
        Cart cart = getExistingCart(userEmail);
        cart.removeItem(bookId);
        return cartMapper.toCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto updateQuantity(String userEmail, Long bookId, int quantity) {
        Cart cart = getExistingCart(userEmail);
        cart.updateItemQuantity(bookId, quantity);
        return cartMapper.toCartDto(cart);
    }

    private Cart getOrCreateCart(String userEmail) {
        return cartRepository.findByUser_Email(userEmail).orElseGet(() -> {
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));
            return cartRepository.save(Cart.createNewCart(user));
        });
    }

    private Cart getExistingCart(String userEmail) {
        return cartRepository.findByUser_Email(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userEmail));
    }
}
