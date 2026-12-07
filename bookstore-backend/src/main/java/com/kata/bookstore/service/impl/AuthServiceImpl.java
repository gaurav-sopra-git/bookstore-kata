package com.kata.bookstore.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.kata.bookstore.dto.RegisterRequest;
import com.kata.bookstore.entity.User;
import com.kata.bookstore.exception.BusinessException;
import com.kata.bookstore.repository.UserRepository;
import com.kata.bookstore.service.AuthService;

import jakarta.transaction.Transactional;


@Service
public class AuthServiceImpl implements AuthService{
	
	
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	
	public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public void register(RegisterRequest request) {

		String email = request.email().trim().toLowerCase();
		String password = request.password();
		String name = request.name();
		
		if (userRepository.existsByEmail(email)) {
			throw new BusinessException("Email is already registered");
		}
		
		String encodedPassword = passwordEncoder.encode(password);
		
		User user = User.create(name, email, encodedPassword);
		userRepository.save(user);
	}

}
