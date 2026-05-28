package com.infy.grocerysync.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.infy.grocerysync.model.UserRole;

import lombok.Data;

@Data
public class UserDTO {
	private Integer id;
	private String name;
	private long phone;
	private String email;
    private String password;
	private UserRole role;
	private String address;
	private List<TagDTO> tags;
	private LocalDateTime createdAt;
}
