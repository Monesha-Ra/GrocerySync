package com.infy.grocerysync.service;

import java.util.List;
import java.util.Optional;

import com.infy.grocerysync.dto.FavouriteDTO;
import com.infy.grocerysync.exception.GroceryException;

public interface FavouriteService {
		public boolean toggleFavourite(Integer userId,Integer ProductId) throws GroceryException;
		public List<Integer> getAllFavouritesByUserId(Integer userId) throws GroceryException;
		
}
