package com.infy.grocerysync.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponseDTO {
	private String role;
	private String authToken;
	private Integer id;
	private String name;
}
