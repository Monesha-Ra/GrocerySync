package com.infy.grocerysync.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.dto.request.LoginRequestDTO;
import com.infy.grocerysync.dto.response.LoginResponseDTO;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.utility.JwtUtil;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private AuthenticationManager authManager;

	@Autowired
	private JwtUtil jwtUtil;

	@PostMapping("/login")
	public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequest) {
		Authentication auth = authManager.authenticate(
				new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
		GSUserDetails user = (GSUserDetails) auth.getPrincipal();
		String authToken = jwtUtil.generateToken(user);
		String userRole = user.getRole().name();
		LoginResponseDTO res = new LoginResponseDTO(userRole, authToken, user.getId(), user.getName());
		return new ResponseEntity<>(res,HttpStatus.OK);
	}
}
