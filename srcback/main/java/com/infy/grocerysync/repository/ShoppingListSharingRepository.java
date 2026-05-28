package com.infy.grocerysync.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.ShoppingListSharing;

@Repository
public interface ShoppingListSharingRepository extends CrudRepository<ShoppingListSharing,Integer> {

	public List<ShoppingListSharing> findByShoppingList_Id(Integer shoppingListId);
	public List<ShoppingListSharing> findByUser_Id(Integer userId);
	
	
	public Optional<ShoppingListSharing> findByShoppingList_IdAndUser_Id(Integer shoppingListId,Integer userId);
	  
	
	
	
}
