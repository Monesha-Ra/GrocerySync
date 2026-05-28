package com.infy.grocerysync.handler;

import java.time.LocalDateTime;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.utility.Error;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@Autowired
	private Environment env;
	
	private static final Log logger = LogFactory.getLog(GlobalExceptionHandler.class);

	@ExceptionHandler(GroceryException.class)
	public ResponseEntity<Error> handleApplicationExceptions(GroceryException e) {
		Error error = new Error();
		error.setErrorCode(e.getMessage());
		error.setStatusCode(e.getStatusCode().value());
		error.setErrorMessage(env.getProperty(e.getMessage()));
		error.setTimestamp(LocalDateTime.now());
		logger.error(e.getMessage(),e);
		return new ResponseEntity<>(error, e.getStatusCode());
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Error> handleValidationError(MethodArgumentNotValidException e){
		Error error = new Error();
		error.setTimestamp(LocalDateTime.now());
		error.setErrors(e.getAllErrors().stream().map(er -> er.getDefaultMessage()).toList());
		error.setErrorMessage("Input validation failed");
		error.setErrorCode("VALIDATION_ERROR");
		error.setStatusCode(HttpStatus.BAD_REQUEST.value());
		return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<Error> handleBadCredentialsException(BadCredentialsException e){
		Error error = new Error();
		error.setErrorCode("AUTH.INVALID_CREDENTIALS");
		error.setStatusCode(HttpStatus.BAD_REQUEST.value());
		error.setErrorMessage(env.getProperty("AUTH.INVALID_CREDENTIALS"));
		error.setTimestamp(LocalDateTime.now());
		logger.error(e.getMessage(),e);
		return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Error> handleGeneralExceptions(Exception e){
		Error error = new Error();
		error.setErrorCode("INTERNAL_SERVER_ERROR");
		error.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		error.setErrorMessage(e.getMessage());
		error.setTimestamp(LocalDateTime.now());
		logger.error(e.getMessage(),e);
		return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<Error> handleAccessDeniedExceptions(AccessDeniedException e) {
		Error error = new Error();
		error.setErrorCode("AUTH.FORBIDDEN");
		error.setStatusCode(HttpStatus.BAD_REQUEST.value());
		error.setErrorMessage(env.getProperty("AUTH.FORBIDDEN"));
		error.setTimestamp(LocalDateTime.now());
		logger.error(e.getMessage(),e);
		return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}
}
