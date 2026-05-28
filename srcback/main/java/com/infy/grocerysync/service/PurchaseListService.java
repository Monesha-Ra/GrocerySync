package com.infy.grocerysync.service;

import java.time.LocalDateTime;
import java.util.List;

import com.infy.grocerysync.dto.PurchaseListDTO;
import com.infy.grocerysync.dto.PurchaseListItemRequestDTO;
import com.infy.grocerysync.dto.SpendingHistoryDTO;
import com.infy.grocerysync.dto.response.PurchaseHistoryDTO;
import com.infy.grocerysync.exception.GroceryException;

public interface PurchaseListService {
	public PurchaseListDTO getPurchaseList(Integer purchaseListId) throws GroceryException;
	public PurchaseListDTO createPurchaseList(List<PurchaseListItemRequestDTO> itemRequests, Integer userId) throws GroceryException;

	public List<SpendingHistoryDTO> getSpendingHistory(
			   Integer userId, LocalDateTime startDate, LocalDateTime endDate
			) throws GroceryException;
	
	public PurchaseHistoryDTO getAllPurchaseListByUser(Integer userId);
}
