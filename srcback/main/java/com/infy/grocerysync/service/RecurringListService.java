package com.infy.grocerysync.service;

import com.infy.grocerysync.entity.ShoppingList;

public interface RecurringListService {

	
 void processRecurringLists() ;
 void updateNextNotification(ShoppingList list);
}
