package com.kata.bookstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kata.bookstore.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>{

	
}
