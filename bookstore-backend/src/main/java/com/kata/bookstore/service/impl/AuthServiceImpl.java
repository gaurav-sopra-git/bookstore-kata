package com.kata.bookstore.service.impl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

import com.kata.bookstore.dto.LoginRequest;
import com.kata.bookstore.dto.RegisterRequest;
import com.kata.bookstore.entity.User;
import com.kata.bookstore.exception.BusinessException;
import com.kata.bookstore.repository.UserRepository;
import com.kata.bookstore.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService{
	
	
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final SecurityContextRepository securityContextRepository;
	
	public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, 
			AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.securityContextRepository = securityContextRepository;
	}

	@Override
	@Transactional
	public void register(RegisterRequest request) {
		
		String email = request.email().trim().toLowerCase();
		log.info("User registration request received for the user {}", email);
		String password = request.password();
		String name = request.name();
		
		if (userRepository.existsByEmail(email)) {
			throw new BusinessException("Email is already registered");
		}
		
		String encodedPassword = passwordEncoder.encode(password);
		
		User user = User.create(name, email, encodedPassword);
		userRepository.save(user);
		log.info("User registration completed for the user {}", email);
	}


	@Override
	public void login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {

		String email = request.email().trim().toLowerCase();
		log.info("Login attempt done by the user {}", email);

		Authentication authentication = authenticationManager
				.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));

		SecurityContext securityContext = SecurityContextHolder.createEmptyContext();

		securityContext.setAuthentication(authentication);
		SecurityContextHolder.setContext(securityContext);

		httpRequest.getSession(true);
		httpRequest.changeSessionId();

		securityContextRepository.saveContext(securityContext, httpRequest, httpResponse);
		log.info("User successfully logged in with email {}", email);
	}


}
