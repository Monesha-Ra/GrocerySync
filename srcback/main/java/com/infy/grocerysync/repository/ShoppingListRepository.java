package com.infy.grocerysync.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.entity.ShoppingListItem;

@Repository
public interface ShoppingListRepository extends CrudRepository<ShoppingList, Integer>{
	
	List<ShoppingList> findByUserId(Integer userId);
	
	Optional<ShoppingList>  findByIdAndUserId(Integer listId, Integer userId);

	@Query("""
		      SELECT s
		      FROM ShoppingList s
		      WHERE s.isRecurring = true
		      AND s.nextNotificationDate <= :currentTime
		      AND s.recurringFrequency > 0
		      """)
		List<ShoppingList> findRecurringListsToNotify(
		       LocalDateTime currentTime
		);
	
	
	
	
}


