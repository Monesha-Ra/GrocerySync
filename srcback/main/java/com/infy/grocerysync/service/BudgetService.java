package com.infy.grocerysync.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.Query;

import com.infy.grocerysync.dto.request.BudgetRequestDTO;
import com.infy.grocerysync.dto.response.BudgetResponseDTO;
import com.infy.grocerysync.entity.RecommendationResponseDTO;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.BudgetType;
public interface BudgetService {

	   BudgetResponseDTO setBudget(
	           Integer userId,
	           BudgetRequestDTO request
	           
	   ) throws GroceryException;

	   BudgetResponseDTO getBudgetSummary(
	           Integer userId
	           
	   ) throws GroceryException;

	BigDecimal getRemainingBudget(User user, BudgetType budgetType, LocalDate StartDate) throws GroceryException;

	
	  
	}