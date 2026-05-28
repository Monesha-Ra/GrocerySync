package com.infy.grocerysync.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.ShoppingListDTO;
import com.infy.grocerysync.dto.ShoppingListSharingDTO;
import com.infy.grocerysync.dto.UserDTO;
import com.infy.grocerysync.dto.request.ShoppingListSharingRequestDTO;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.entity.ShoppingListSharing;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.PermissionType;
import com.infy.grocerysync.repository.ShoppingListRepository;
import com.infy.grocerysync.repository.ShoppingListSharingRepository;
import com.infy.grocerysync.repository.UserRepository;

@Service
public class ShoppingListSharingServiceImpl implements ShoppingListSharingService {

	
	@Autowired 
	private ShoppingListRepository shoppingListRepo;
	
	@Autowired
	private ShoppingListSharingRepository shoppingListSharingRepo;
	private ModelMapper mapper=new ModelMapper();
	@Autowired
	private UserRepository userRepo;
	public ShoppingListSharingDTO shareList(ShoppingListSharingRequestDTO shareList) throws GroceryException {
		ShoppingList shoppingList=shoppingListRepo.findById(shareList.getShoppingListId()).orElseThrow(()->new GroceryException("SERVICE.SHOPPINGLIST.LIST_NOT_FOUND",HttpStatus.NOT_FOUND));
		ShoppingListSharingDTO sharingdto=new ShoppingListSharingDTO();
		User user =userRepo.findByEmail(shareList.getEmail()).orElseThrow(()->new GroceryException("SERVICE.USER.EMAIL_NOT_FOUND",HttpStatus.NOT_FOUND));
		if (shoppingList.getUser().getId()!=user.getId()) {
			boolean exists=shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(shareList.getShoppingListId(), user.getId()).isPresent();
			
			if (exists) {
				throw new GroceryException("SERVICE.SHOPPINGLISTSHARING.ALREADY_SHARED",HttpStatus.CONFLICT);
			}
			ShoppingListSharing sharing=new ShoppingListSharing();
			sharing.setShoppingList(shoppingList);
			sharing.setUser(user);
			sharing.setPermission(PermissionType.valueOf(shareList.getPermission().toString().toUpperCase()));
			shoppingListSharingRepo.save(sharing);
			
			
			ShoppingListDTO shoppingListdto=new ShoppingListDTO();
			mapper.map(sharing.getShoppingList(), ShoppingListDTO.class);
			
			UserDTO userdto=mapper.map(sharing.getUser(),UserDTO.class);
			sharingdto.setPermission(PermissionType.valueOf(sharing.getPermission().toString().toUpperCase()));
			sharingdto.setShoppingList(shoppingListdto);
			sharingdto.setUser(userdto);
			
		}
		else {
			throw new GroceryException("SERVICE.SHOPPINGLISTSHARING.NOT_SHARABLE",HttpStatus.BAD_REQUEST);
		}
		return sharingdto;
	}
	
	
	public List<ShoppingListSharingDTO> getAllShares(Integer shoppingListId,Integer userId) throws GroceryException{
		List<ShoppingListSharing> shoppingshares=shoppingListSharingRepo.findByShoppingList_Id(shoppingListId);
		
		
		ShoppingList shoppingList=shoppingListRepo.findById(shoppingListId).orElseThrow(()->new GroceryException("SERVICE.SHOPPINGLIST.LIST_NOT_FOUND",HttpStatus.NOT_FOUND));
		
		if (!shoppingList.getUser().getId().equals(userId)) {
			throw new GroceryException("SERVICE.SHOPPINGLISTSHARING.OWNER_ONLY",HttpStatus.FORBIDDEN);
		}
		if (shoppingshares.isEmpty()) {
			throw new GroceryException("SERVICE.SHOPPINGLISTSHARING.NOT_FOUND",HttpStatus.NOT_FOUND);
		}
		List<ShoppingListSharingDTO> shoppingsharesdto=mapper.map(shoppingshares, List.class);
		return shoppingsharesdto;
		
	}
	public ShoppingListSharingDTO updatePermission(Integer shareId,PermissionType permission,Integer userId) throws GroceryException {
		ShoppingListSharing sharing=shoppingListSharingRepo.findById(shareId).orElseThrow(()->new GroceryException("SERVICE.SHOPPINGLISTSHARING.GIVEN_ID_NOT_FOUND",HttpStatus.NOT_FOUND));
		
		if (!sharing.getShoppingList().getUser().getId().equals(userId)) {
			throw new GroceryException("SERVICE.SHOPPINGLISTSHARING.UPDATE_PERMISSION_REQUIRED",HttpStatus.FORBIDDEN);
		}
		sharing.setPermission(permission);
		
		shoppingListSharingRepo.save(sharing);
		return mapper.map(sharing,ShoppingListSharingDTO.class);
		
	}
	
	
	
	
	
	public List<ShoppingListSharingDTO> getAllUserShares(Integer userId) throws GroceryException{
		List<ShoppingListSharing> shoppingshares=shoppingListSharingRepo.findByUser_Id(userId);
		

		List<ShoppingListSharingDTO> shoppingsharesdto=mapper.map(shoppingshares, List.class);
		return shoppingsharesdto;
	}
}
