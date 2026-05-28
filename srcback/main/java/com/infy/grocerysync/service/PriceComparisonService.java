package com.infy.grocerysync.service;

import java.util.List;

import com.infy.grocerysync.dto.request.PriceComparisonRequestDTO;
import com.infy.grocerysync.dto.response.ProductPriceComparisonDTO;
import com.infy.grocerysync.exception.GroceryException;

public interface PriceComparisonService {

	
	
	  List<ProductPriceComparisonDTO> comparePrices(
	            PriceComparisonRequestDTO request
	    ) throws GroceryException;
}
