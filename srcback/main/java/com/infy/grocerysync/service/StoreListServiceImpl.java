package com.infy.grocerysync.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.StoreDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.StoreListRepository;

@Service
public class StoreListServiceImpl implements StoreListService{

	@Autowired 
	private StoreListRepository storelistRepo;
	
	private ModelMapper mapper = new ModelMapper();
	@Override
	public List<StoreDTO> getAllStores() throws GroceryException {
		List<com.infy.grocerysync.entity.Store> stores=storelistRepo.findAll();
		if(stores.isEmpty()) {
			throw new GroceryException("No Stores Available");
		}
		
		return stores.stream().map(store->mapper.map(store, StoreDTO.class)).collect(Collectors.toList());
	}

}
