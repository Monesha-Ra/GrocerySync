package com.infy.grocerysync.exception;

import org.springframework.http.HttpStatus;


public class GroceryException extends Exception {


	private static final long serialVersionUID = 1L;
	private HttpStatus statusCode;

	public GroceryException(String message) {
		super(message);
		this.statusCode = HttpStatus.INTERNAL_SERVER_ERROR;
	}
	
	public GroceryException(String message,HttpStatus statusCode) {
		super(message);
		this.statusCode = statusCode;
	}
	
	
	public HttpStatus getStatusCode() {
		return statusCode;
	}
}
