package com.kata.bookstore.exception;



public class ResourceNotFoundException extends RuntimeException {


	private static final long serialVersionUID = 1313329835983798160L;

	public ResourceNotFoundException(String message) {
		super(message);
	}

}