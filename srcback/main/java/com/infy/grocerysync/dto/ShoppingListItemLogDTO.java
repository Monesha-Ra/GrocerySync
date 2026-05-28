package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import com.infy.grocerysync.model.ShoppingListLogType;

import lombok.Data;

@Data
public class ShoppingListItemLogDTO {

	private Integer id;

	private UserDTO user;

	private ShoppingListItemDTO shoppingListItem;

	private ShoppingListLogType action;

	private LocalDateTime createdAt;
	
	private Boolean recurring_list_log;
}
