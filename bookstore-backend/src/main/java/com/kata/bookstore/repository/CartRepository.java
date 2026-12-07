package com.kata.bookstore.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kata.bookstore.entity.Cart;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long>{

	@EntityGraph(attributePaths = {"items", "items.book"})
	Optional<Cart> findByUser_Email(String userEmail);
}
