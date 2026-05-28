package com.infy.grocerysync.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.dto.ShoppingListItemDTO;
import com.infy.grocerysync.entity.ShoppingListItem;
import com.infy.grocerysync.entity.User;

import jakarta.transaction.Transactional;


@Repository
public interface ShoppingListItemRepository extends CrudRepository<ShoppingListItem, Integer>{

	List<ShoppingListItem> findByShoppingListId(Integer listId);
	
    @Transactional
	@Modifying
    @Query("DELETE FROM ShoppingListItem i WHERE i.shoppingList.id = :listId")
    void deleteByShoppingListId(@Param("listId") Integer listId);
	
    Optional<ShoppingListItem> findByShoppingListIdAndProductId(Integer shoppingListId, Integer productId);

	Optional<ShoppingListItem> findByShoppingListIdAndProductIdAndShoppingListUserId(Integer shoppinglistId, Integer productId,
			Integer userId);

//	List<ShoppingListItem> findByShoppingListId(Integer shoppingListId);
	

}
	
	


