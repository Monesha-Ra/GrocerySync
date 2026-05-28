package com.infy.grocerysync.service;

import java.util.List;

import com.infy.grocerysync.dto.StoreDTO;
import com.infy.grocerysync.exception.GroceryException;

public interface StoreListService {
	List<StoreDTO> getAllStores() throws GroceryException;
}
