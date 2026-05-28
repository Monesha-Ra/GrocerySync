package com.infy.grocerysync.service;

import com.infy.grocerysync.exception.GroceryException;

public interface ShoppingListPermissionService {

	
	
	void validatePermissionAccess(Integer shoppingListId,Integer loggedInUserId) throws GroceryException;
}
