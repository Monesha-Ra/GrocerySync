package com.infy.grocerysync.handler;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infy.grocerysync.utility.Error;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class ForbiddenRequestHandler implements AccessDeniedHandler {
	
	private final static String ERROR_CODE = "AUTH.FORBIDDEN";
	
	@Autowired
	private ObjectMapper objectMapper;
	
	@Autowired
	private Environment env;

	@Override
	public void handle(HttpServletRequest request,
			HttpServletResponse response,
			AccessDeniedException accessDeniedException) throws IOException, ServletException {

		Error error = new Error(ERROR_CODE, 403, env.getProperty(ERROR_CODE), null,LocalDateTime.now());
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		
		response.setContentType("application/json");
		response.getWriter().write(objectMapper.writeValueAsString(error));
		
	}

}

