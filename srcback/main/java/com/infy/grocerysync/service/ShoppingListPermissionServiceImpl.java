package com.infy.grocerysync.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.entity.ShoppingListSharing;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.PermissionType;
import com.infy.grocerysync.repository.ShoppingListRepository;
import com.infy.grocerysync.repository.ShoppingListSharingRepository;
import com.infy.grocerysync.repository.UserRepository;

@Service
public class ShoppingListPermissionServiceImpl implements  ShoppingListPermissionService{

	

	@Autowired
	private UserRepository userRepo;
	@Autowired
	private ShoppingListRepository shoppingListRepo;

	@Autowired
	ShoppingListSharingRepository shoppingListSharingRepo;
	public void validatePermissionAccess(Integer shoppingListId,Integer loggedInUserId) throws GroceryException{
		ShoppingList shoppingList=shoppingListRepo.findById(shoppingListId).orElseThrow(()->new GroceryException("SERVICE.SHOPPINGLIST.LIST_NOT_FOUND",HttpStatus.NOT_FOUND));
		if (shoppingList.getUser().getId().equals(loggedInUserId))return ;
		
		
		Optional<ShoppingListSharing> sharing=shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(shoppingListId, loggedInUserId);
		
		if (sharing.isEmpty())throw new GroceryException("SERVICE.SHOPPINGLISTSHARING.NO_PERMISSION",HttpStatus.FORBIDDEN);
		
		if(!sharing.get().getPermission().equals(PermissionType.UPDATE)) {
			throw new GroceryException("SERVICE.SHOPPINGLISTSHARING.UPDATE_PERMISSION_REQUIRED",HttpStatus.FORBIDDEN);
		}
		
	}
}
