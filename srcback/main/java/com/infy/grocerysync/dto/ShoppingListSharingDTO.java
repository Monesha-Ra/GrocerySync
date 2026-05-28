package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import com.infy.grocerysync.model.PermissionType;

import lombok.Data;

@Data

public class ShoppingListSharingDTO {

	private Integer id;
	private ShoppingListDTO shoppingList;
	private UserDTO user;
	private PermissionType permission;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

}
