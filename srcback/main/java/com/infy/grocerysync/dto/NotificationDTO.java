package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import com.infy.grocerysync.entity.DeliverySchedule;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.model.NotificationType;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data	
@NoArgsConstructor
public class NotificationDTO {
	private Integer id;
//	private UserDTO user;
	private NotificationType type;
	private	String message;
	private LocalDateTime expiration;
	private Boolean isRead;
	private String name;
	private ShoppingList shoppingList;
	
	
}


