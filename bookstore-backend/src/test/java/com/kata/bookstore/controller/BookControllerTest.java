package com.kata.bookstore.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.kata.bookstore.dto.BookPriceDto;
import com.kata.bookstore.dto.BookResponseDto;
import com.kata.bookstore.service.BookService;

@WebMvcTest(BookController.class)
public class BookControllerTest {

	@MockitoBean
	private  BookService bookService;
	
	@Autowired
	private MockMvc mockMvc;
	
	 private Page<BookResponseDto> bookPage;
	 private List<BookResponseDto> pagedBookResponse; 
	 
	@BeforeEach
	void setUp() {
		List<BookPriceDto> bookPriceDto = List.of(new BookPriceDto(new BigDecimal(1.23), "EUR"));
		pagedBookResponse = List.of(new BookResponseDto(1L, bookPriceDto, "Prem Chand", 
				"Gaban", 10, "", "") );
		bookPage = new PageImpl<>(pagedBookResponse);
	}
	
	@Test
	void testGetAllBooks() throws Exception{
		when(bookService.getAllBooks( any (Pageable.class) ))
		.thenReturn(bookPage);
		
		 mockMvc.perform(get("/api/books"))
         .andExpect(status().isOk())
         .andExpect(jsonPath("$.content[0].id").value(1))
         .andExpect(jsonPath("$.content[0].author").value("Prem Chand"))
         .andExpect(jsonPath("$.content[0].title").value("Gaban"))
         .andExpect(jsonPath("$.content[0].stock").value(10))
         .andExpect(jsonPath("$.content[0].prices[0].currency").value("EUR"))
         .andExpect(jsonPath("$.content[0].prices[0].price").value(1.23));
	}
	
	
	@Test
	void testSearchBooks() throws Exception{
		when(bookService.findBook( anyString()))
		.thenReturn(pagedBookResponse);
		
		 mockMvc.perform(get("/api/books/search").param("searchTerm", "Gaban"))
	    .andExpect(status().isOk())
	    .andExpect(jsonPath("$[0].author").value("Prem Chand"))
	    .andExpect(jsonPath("$[0].title").value("Gaban"))
	    .andDo(print());
	}
}
