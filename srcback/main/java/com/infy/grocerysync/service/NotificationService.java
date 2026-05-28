package com.infy.grocerysync.service;

import java.time.LocalDateTime;
import java.util.List;

import com.infy.grocerysync.dto.NotificationDTO;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.exception.GroceryException;

public interface NotificationService {
	public void deleteNotification(Integer id) throws GroceryException;
	public void readNotification(Integer notificationId) throws GroceryException;
	
	void createRecurringNotifications(ShoppingList shoppingList) throws GroceryException;
	List<NotificationDTO> getAllNotifications(Integer userId) throws GroceryException;
}
