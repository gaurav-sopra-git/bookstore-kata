package com.kata.bookstore.service;

import com.kata.bookstore.dto.LoginRequest;
import com.kata.bookstore.dto.RegisterRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

	void register(RegisterRequest request);
	
	void login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse);
}
