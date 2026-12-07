package com.kata.bookstore.exception;

public class BusinessException extends RuntimeException {

	private static final long serialVersionUID = -6814037616494577978L;

	public BusinessException(String message) {
		super(message);
	}
}
