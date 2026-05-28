package com.infy.grocerysync.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

import com.infy.grocerysync.entity.PurchaseList;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.model.BudgetType;

@Repository
public interface PurchaseListRepository extends CrudRepository<PurchaseList, Integer>{
	List<PurchaseList> findByUserId(Integer userId);
//	List<PurchaseList> findByShoppingListId(Integer shoppingListId);
//	
//	void deleteByShoppingListId(Integer shoppingListId);

	List<PurchaseList> findByUserIdAndCreatedAtBetween(
			   Integer userId,
			   LocalDateTime startDate,
			   LocalDateTime endDate
			);
	
	
	 @Query("SELECT SUM(p.totalAmount) FROM PurchaseList p WHERE p.user = :user AND p.createdAt BETWEEN :start AND :end")
	 BigDecimal getTotalSpentByUserAndDateRange(User user, LocalDateTime start, LocalDateTime end);
	
}
