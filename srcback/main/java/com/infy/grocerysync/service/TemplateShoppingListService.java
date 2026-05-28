package com.infy.grocerysync.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.ShoppingListDTO;
import com.infy.grocerysync.dto.TemplateShoppingListDTO;
import com.infy.grocerysync.dto.TemplateShoppingListItemDTO;
import com.infy.grocerysync.exception.GroceryException;

public interface TemplateShoppingListService {

	   List<TemplateShoppingListDTO>
	   getUserTemplates(Integer userId)
	           throws GroceryException;

	   TemplateShoppingListDTO
	   getTemplateById(
	           Integer templateId,
	           Integer userId
	   ) throws GroceryException;

	   TemplateShoppingListDTO
	   createTemplate(
	           TemplateShoppingListDTO request,
	           Integer userId
	   ) throws GroceryException;

	   TemplateShoppingListItemDTO
	   addItemToTemplate(
	           Integer templateId,
	           Integer productId,
	           Integer userId
	   ) throws GroceryException;

	   TemplateShoppingListItemDTO
	   updateQuantity(
	           Integer templateItemId,
	           Integer quantity,
	           Integer userId
	   ) throws GroceryException;

	   void removeItem(
	           Integer templateItemId,
	           Integer userId
	   ) throws GroceryException;

	   void deleteTemplate(
	           Integer templateId,
	           Integer userId
	   ) throws GroceryException;

	   ShoppingListDTO
	   useTemplate(
	           Integer templateId,
	           String templateName,
	           Integer userId
	   ) throws GroceryException;
	}