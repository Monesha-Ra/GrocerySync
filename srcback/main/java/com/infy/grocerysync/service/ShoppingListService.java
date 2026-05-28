package com.infy.grocerysync.service;

import java.util.List;

import com.infy.grocerysync.dto.RecurringListDTO;
import com.infy.grocerysync.dto.ShoppingListDTO;
import com.infy.grocerysync.dto.ShoppingListItemDTO;
import com.infy.grocerysync.dto.ShoppingListItemLogDTO;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.exception.GroceryException;

public interface ShoppingListService {

	
	
	void deleteList(Integer listId) throws GroceryException;
	
	ShoppingListDTO getShoppingListById(Integer listId) throws GroceryException;

	ShoppingListItemDTO updateQuantity( Integer productId, int quantity,Integer userId) throws GroceryException;
	
	void removeItem(Integer productId,Integer userId) throws GroceryException;

	List<ShoppingListDTO> getUserLists(Integer userId) throws GroceryException;

	ShoppingListDTO createList(ShoppingListDTO request, Integer userId) throws GroceryException;

	ShoppingListItemDTO addItemToList(Integer listId, Integer productId,Integer userId) throws GroceryException;
	
	void setNotificationThreshold(Integer shoppingListItemId,Double notificationThreshold) throws GroceryException;
	
	List<ShoppingListItemLogDTO> getShoppingListLogs(Integer shoppingListId,Integer userId) throws GroceryException;
	
	ShoppingList useTemplate(
		       Integer templateId,
		       String shoppingListName,
		       Integer userId
		) throws GroceryException;
	

	ShoppingListDTO markAsRecurring(Integer shoppingListId, RecurringListDTO dto, Integer userId)
			throws GroceryException;

	
	void removeRecurring(Integer listId);


	
}
