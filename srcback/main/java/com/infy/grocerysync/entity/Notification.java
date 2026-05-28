package com.infy.grocerysync.entity;

import java.time.LocalDateTime;

import com.infy.grocerysync.model.NotificationType;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Notification {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer id;
	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;
	@Enumerated(EnumType.STRING)
	private NotificationType type;
	private	String message;
	private LocalDateTime expiration;
	
	@OneToOne
	@JoinColumn(name = "delivery_schedule_id")
	private DeliverySchedule deliverySchedule;
	
	@ManyToOne
	@JoinColumn(name = "shopping_list_id")
	private ShoppingList shoppingList;
	
	@OneToOne
	@JoinColumn(name = "inventory_item_id")
	private InventoryItem inventoryItem;
	
	private Boolean isRead = false;
	
	
}


