package com.kata.bookstore.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kata.bookstore.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

	@EntityGraph(attributePaths = { "items", "payment" })
	Optional<Order> findByOrderNumberAndUser_Email(UUID orderNumber, String userEmail);

	@EntityGraph(attributePaths = { "items", "payment" })
	List<Order> findAllByUser_EmailOrderByCreatedAtDesc(String userEmail);


}
