package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class NotesDTO {
	private Integer id;
	
	private String note;
	
	private UserDTO user;
	
	private ShoppingListItemDTO shoppingListItem;
	private LocalDateTime createdAt;
}
