package com.infy.grocerysync.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.entity.Favourite;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.FavouriteRepository;
import com.infy.grocerysync.repository.ProductRepository;
import com.infy.grocerysync.repository.ShoppingListItemRepository;
import com.infy.grocerysync.repository.UserRepository;



@Service
public class FavouriteServiceImpl implements FavouriteService {

	
	
	@Autowired
	private FavouriteRepository favRepo;
	
	
	@Autowired
	private ProductRepository prodRepo;
	
	@Autowired
	private UserRepository userRepo;
	
	
	
	private ModelMapper mapper=new ModelMapper();
	
	public boolean toggleFavourite(Integer userId,Integer productId) throws GroceryException{
		Optional<Favourite> existing=favRepo.findByUserIdAndProductId(userId, productId);
		
		if (existing.isPresent()) {
			favRepo.delete(existing.get());
			
			
			return false;
		}
		
		Favourite fav=new Favourite();
		fav.setProduct(prodRepo.getById(productId));
		fav.setUser(userRepo.findById(userId).orElseThrow(()->new GroceryException("SERVICE.USER.NOT_FOUND",HttpStatus.NOT_FOUND)));
		favRepo.save(fav);
		return true;
	}
	
	public List<Integer> getAllFavouritesByUserId(Integer userId) throws GroceryException{
		
		
		List<Favourite> favs=favRepo.findByUserId(userId);
		if (favs.isEmpty()) {
			throw new GroceryException("SERVICE.FAVOURITE.NOT_FOUND",HttpStatus.NOT_FOUND);
		}
		List<Integer> ids=favs.stream().map((fav)->{
			return fav.getProduct().getId();
		}).collect(Collectors.toList());
		return ids;
	}
	
	
	
}
