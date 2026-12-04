package com.kata.bookstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kata.bookstore.entity.Cart;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long>{

	
}
