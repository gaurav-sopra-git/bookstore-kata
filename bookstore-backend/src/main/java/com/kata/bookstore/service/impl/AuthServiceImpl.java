package com.kata.bookstore.service.impl;

import java.util.Locale;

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
		String password = request.password();
		String name = request.name();
		
		if (userRepository.existsByEmail(email)) {
			throw new BusinessException("Email is already registered");
		}
		
		String encodedPassword = passwordEncoder.encode(password);
		
		User user = User.create(name, email, encodedPassword);
		userRepository.save(user);
	}


	@Override
	public void login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {

		String email = request.email().trim().toLowerCase();

		// 1. Authenticate credentials
		Authentication authentication = authenticationManager
				.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));

		// 2. Create authenticated SecurityContext
		SecurityContext securityContext = SecurityContextHolder.createEmptyContext();

		securityContext.setAuthentication(authentication);
		SecurityContextHolder.setContext(securityContext);

		// 3. Protect against session fixation
		httpRequest.getSession(true);
		httpRequest.changeSessionId();

		// 4. Persist authentication in HTTP session
		securityContextRepository.saveContext(securityContext, httpRequest, httpResponse);
	}


}
