package com.infy.grocerysync.service;

import java.util.List;

import com.infy.grocerysync.dto.request.PriceTrendRequestDTO;
import com.infy.grocerysync.dto.response.PriceTrendResponseDTO;
import com.infy.grocerysync.exception.GroceryException;

public interface PriceTrendService {
	public List<PriceTrendResponseDTO> getPriceTrend(PriceTrendRequestDTO request) throws GroceryException;
}
