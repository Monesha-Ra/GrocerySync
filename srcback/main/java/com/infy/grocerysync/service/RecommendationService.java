package com.infy.grocerysync.service;

import java.math.BigDecimal;

import com.infy.grocerysync.entity.RecommendationResponseDTO;
import com.infy.grocerysync.exception.GroceryException;

public interface RecommendationService {
	

	RecommendationResponseDTO getRecommendations(BigDecimal cartTotal,Integer shoppingListId, Integer userId) throws GroceryException;
}
