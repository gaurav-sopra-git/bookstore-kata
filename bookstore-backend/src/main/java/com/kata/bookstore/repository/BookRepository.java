package com.kata.bookstore.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.kata.bookstore.entity.Book;

@Repository
public interface BookRepository extends JpaRepository<Book, Long>{
	
	
	String SEARCH_QUERY = """
			SELECT b FROM Book b
			WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :searchText, '%'))
			OR LOWER(b.author) LIKE LOWER(CONCAT('%', :searchText, '%'))
			""";

	@Query(SEARCH_QUERY)
	List<Book> searchBook(@Param("searchText") String searchText);

}
