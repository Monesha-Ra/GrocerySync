package com.infy.grocerysync.handler;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infy.grocerysync.utility.Error;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class UnauthenticatedRequestHandler implements AuthenticationEntryPoint {

	private static final String ERROR_CODE = "AUTH.UNAUTHENTICATED";

	@Autowired
	private Environment env;

	@Autowired
	private ObjectMapper objectMapper;

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException, ServletException {
		Error error = new Error();
		error.setErrorCode(ERROR_CODE);
		error.setErrorMessage(env.getProperty(ERROR_CODE));
		error.setStatusCode(401);
		error.setTimestamp(LocalDateTime.now());

		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

		response.setContentType("application/json");

		response.getWriter().write(objectMapper.writeValueAsString(error));

	}

}
