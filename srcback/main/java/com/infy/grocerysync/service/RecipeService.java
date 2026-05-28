package com.infy.grocerysync.service;

import java.util.List;

import com.infy.grocerysync.dto.PantryItemsDTO;
import com.infy.grocerysync.dto.RecipeDTO;
import com.infy.grocerysync.dto.request.PantryCustomRequest;
import com.infy.grocerysync.dto.request.PantryItemsRequest;
import com.infy.grocerysync.exception.GroceryException;

public interface RecipeService {
	List<RecipeDTO> searchByIngredient(String ingredient) throws GroceryException;
	List<RecipeDTO> getRecipesByShoppingList(Integer shoppingListId) throws GroceryException;
	List<RecipeDTO> getRecipesByPantry(Integer userId) throws GroceryException;
	PantryItemsDTO addToPantry(Integer userId, PantryItemsRequest request) throws GroceryException;
	List<PantryItemsDTO> getPantry(Integer userId) throws GroceryException;
	PantryItemsDTO addCustomToPantry(Integer userId, PantryCustomRequest request) throws GroceryException;
	void removeFromPantry(Integer userId, Integer pantryItemsId) throws GroceryException;
}