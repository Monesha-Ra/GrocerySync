package com.infy.grocerysync.service;

import java.util.List;

import com.infy.grocerysync.dto.ShoppingListSharingDTO;
import com.infy.grocerysync.dto.request.ShoppingListSharingRequestDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.PermissionType;

public interface ShoppingListSharingService {
	public ShoppingListSharingDTO updatePermission(Integer shareId,PermissionType permission,Integer userId) throws GroceryException;

	public ShoppingListSharingDTO shareList(ShoppingListSharingRequestDTO shareList) throws GroceryException;
	public List<ShoppingListSharingDTO> getAllShares(Integer shoppingListId,Integer userId) throws GroceryException;

	public List<ShoppingListSharingDTO> getAllUserShares(Integer userId) throws GroceryException;
}
