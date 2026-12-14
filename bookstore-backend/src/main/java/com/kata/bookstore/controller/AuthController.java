package com.kata.bookstore.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kata.bookstore.dto.LoginRequest;
import com.kata.bookstore.dto.RegisterRequest;
import com.kata.bookstore.dto.UserDto;
import com.kata.bookstore.mapper.UserDtoMapper;
import com.kata.bookstore.security.CustomUserDetails;
import com.kata.bookstore.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;
	  private final UserDtoMapper userDtoMapper;
	
	public AuthController(AuthService authService, UserDtoMapper userDtoMapper) {
		this.authService = authService;
		this.userDtoMapper = userDtoMapper;
		
	}
	
	@PostMapping("/register")
	public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
		authService.register(request);
		log.info("Registering new user with email {} ",  request.email());
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}
	 
	
	@PostMapping("/login")
	public ResponseEntity<Void> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest,
			HttpServletResponse httpResponse) {
		log.info("Login attempt for user with email {} ",  request.email());
		authService.login(request, httpRequest, httpResponse);
		return ResponseEntity.ok().build();
	}
	

	@GetMapping("/csrf")
	public CsrfToken csrf(CsrfToken csrfToken) {
	    return csrfToken;
	}
	
	@GetMapping("/me")
    public UserDto getCurrentUser(@AuthenticationPrincipal CustomUserDetails userDetails) {
		 return userDtoMapper.toUserDto(userDetails.getUser());
    }

}
