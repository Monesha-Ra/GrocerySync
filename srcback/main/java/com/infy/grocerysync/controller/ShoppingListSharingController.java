package com.infy.grocerysync.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.dto.ShoppingListSharingDTO;
import com.infy.grocerysync.dto.request.ShoppingListSharingRequestDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.model.PermissionType;
import com.infy.grocerysync.service.ShoppingListSharingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/sharing")
@CrossOrigin(origins="http://localhost:3000")
public class ShoppingListSharingController {
	
	
	@Autowired 
	ShoppingListSharingService shoppingListSharingService;
	
	private static final String IS_USER = "hasRole('USER')";
	@PostMapping("/share")
	@PreAuthorize(IS_USER)
	public ResponseEntity<ShoppingListSharingDTO> shareList(@Valid @RequestBody ShoppingListSharingRequestDTO shareList) throws GroceryException{
		
		ShoppingListSharingDTO sharingdto=shoppingListSharingService.shareList(shareList);
		return  new ResponseEntity<ShoppingListSharingDTO>(sharingdto,HttpStatus.CREATED);
	}
	@GetMapping("/getAllShares")
	@PreAuthorize(IS_USER)
	public ResponseEntity<List<ShoppingListSharingDTO>> getAllShares(@RequestParam Integer shoppingListId,@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
		
		List<ShoppingListSharingDTO> sharingdto=shoppingListSharingService.getAllShares(shoppingListId,user.getId());
		return  new ResponseEntity<List<ShoppingListSharingDTO>>(sharingdto,HttpStatus.OK);
	}
	
	@PutMapping("/update")
	@PreAuthorize(IS_USER)
	public ResponseEntity<ShoppingListSharingDTO> updatePermission(@RequestParam Integer shareId,@RequestParam PermissionType permission,@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
		ShoppingListSharingDTO sharingdto=shoppingListSharingService.updatePermission(shareId, permission, user.getId());
		
		return new ResponseEntity<ShoppingListSharingDTO>(sharingdto,HttpStatus.OK);
		
	}
	
	
	@GetMapping("/viewLists")
	@PreAuthorize(IS_USER)
	public ResponseEntity<List<ShoppingListSharingDTO>> getViewLists(@RequestParam Integer shoppingListId,
			@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
		
		List<ShoppingListSharingDTO> lists=shoppingListSharingService.getAllShares(shoppingListId, user.getId());
		
		
		return new ResponseEntity<List<ShoppingListSharingDTO>> (lists,HttpStatus.OK);
		
	}
	@GetMapping("/getAllUserShares")
	@PreAuthorize(IS_USER)
	public ResponseEntity<List<ShoppingListSharingDTO>> getAllUserShares(@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
		
		List<ShoppingListSharingDTO> sharingdto=shoppingListSharingService.getAllUserShares(user.getId());
		return  new ResponseEntity<List<ShoppingListSharingDTO>>(sharingdto,HttpStatus.OK);
	}

}
