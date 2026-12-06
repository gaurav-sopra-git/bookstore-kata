package com.kata.bookstore.exception;

public class UserNotFoundException extends RuntimeException{


	private static final long serialVersionUID = -8156127815811395806L;

	public UserNotFoundException(String message) {
		super(message);
	}
}
