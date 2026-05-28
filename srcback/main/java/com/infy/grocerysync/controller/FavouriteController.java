package com.infy.grocerysync.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.service.FavouriteService;


@RestController
@RequestMapping("/favourite")
@CrossOrigin(origins="http://localhost:3000")
public class FavouriteController {
	private static final String IS_USER = "hasRole('USER')";
	 
	@Autowired
	private FavouriteService favouriteService;
	
	@PostMapping("/toggle/{productId}")
	@PreAuthorize(IS_USER)
	public ResponseEntity<Boolean> toggle(@PathVariable Integer productId,@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
		return new ResponseEntity<Boolean>(favouriteService.toggleFavourite(user.getId(), productId),HttpStatus.CREATED);
	}
	@GetMapping("/getAllFavourites")
	@PreAuthorize(IS_USER)
	public ResponseEntity<List<Integer>> getAllFavourites(@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
		List<Integer> ids=favouriteService.getAllFavouritesByUserId(user.getId());
		if(ids.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		return new ResponseEntity<List<Integer>>(ids,HttpStatus.OK);
	}
	
	

	
	
	
}
