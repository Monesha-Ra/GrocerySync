package com.infy.grocerysync.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.PriceHistory;

@Repository
public interface PriceTrendRepository extends JpaRepository<PriceHistory, Integer>{
	@Query("SELECT ph FROM PriceHistory ph JOIN ph.inventoryItem ii JOIN ii.product p JOIN ii.store s WHERE p.id = :productId AND s.id= :storeId AND ph.recordedAt <= CURRENT_TIMESTAMP ORDER BY ph.recordedAt ASC")
	List<PriceHistory> findTrend(@Param("productId") Integer productId,@Param("storeId") Integer storeId);
	
}
