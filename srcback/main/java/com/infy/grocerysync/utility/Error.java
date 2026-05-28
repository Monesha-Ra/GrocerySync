package com.infy.grocerysync.utility;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data	
@NoArgsConstructor
@AllArgsConstructor
public class Error {
	private String errorCode;
	private Integer statusCode;
	private String errorMessage;
	private List<String> errors;
	private LocalDateTime timestamp;
}