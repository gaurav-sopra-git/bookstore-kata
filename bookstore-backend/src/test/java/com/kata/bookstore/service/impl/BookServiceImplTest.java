package com.kata.bookstore.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.kata.bookstore.dto.BookResponseDto;
import com.kata.bookstore.entity.Book;
import com.kata.bookstore.mapper.BookMapper;
import com.kata.bookstore.repository.BookRepository;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookMapper bookMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    void testGetAllBooks() {
        Pageable pageable = PageRequest.of(1, 10);
        Book book = org.mockito.Mockito.mock(Book.class);
        BookResponseDto response = new BookResponseDto(1L, List.of(), "Prem Chand", "Gaban", 10, "", "");
        Page<Book> repositoryPage = new PageImpl<>(List.of(book), pageable, 21);
        when(bookRepository.findAll(pageable)).thenReturn(repositoryPage);
        when(bookMapper.toBookResponse(book)).thenReturn(response);

        Page<BookResponseDto> result = bookService.getAllBooks(pageable);

        assertEquals(21, result.getTotalElements());
        assertEquals(3, result.getTotalPages());
        assertEquals(1, result.getNumber());
        assertEquals(10, result.getSize());
        assertEquals(response, result.getContent().get(0));
        verify(bookRepository).findAll(pageable);
        verify(bookMapper).toBookResponse(book);
    }

    @Test
    void testFindBook() {
        Book book = org.mockito.Mockito.mock(Book.class);
        BookResponseDto response = new BookResponseDto(1L, List.of(), "Prem Chand", "Gaban", 10, "", "");
        when(bookRepository.searchBook("Gaban")).thenReturn(List.of(book));
        when(bookMapper.toBookResponse(book)).thenReturn(response);

        List<BookResponseDto> result = bookService.findBook("  Gaban  ");

        assertEquals(List.of(response), result);
        verify(bookRepository).searchBook("Gaban");
        verify(bookMapper).toBookResponse(book);
    }


    @Test
    void testGetById() {
        Book book = org.mockito.Mockito.mock(Book.class);
        BookResponseDto response = new BookResponseDto(1L, List.of(), "Prem Chand", "Gaban", 10, "", "");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookMapper.toBookResponse(book)).thenReturn(response);

        BookResponseDto result = bookService.getById("1");

        assertSame(response, result);
        verify(bookRepository).findById(1L);
        verify(bookMapper).toBookResponse(book);
    }

}
