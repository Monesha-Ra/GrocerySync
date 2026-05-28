package com.infy.grocerysync.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.ShoppingListItemLog;

import jakarta.transaction.Transactional;


@Repository
public interface ShoppingListItemLogRepository extends JpaRepository<ShoppingListItemLog,Integer>{

	
	List<ShoppingListItemLog> findByShoppingListItem_ShoppingList_IdOrderByCreatedAtDescId(Integer shoppingListId);
	
	@Transactional
	void deleteByShoppingListItemId(Integer shoppingListId);
	
}
