package com.infy.grocerysync.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.Promotion;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Integer> {
	@Query("SELECT p FROM Promotion p WHERE p.store.admin.id=:adminId AND CURRENT_TIMESTAMP < p.endDate AND NOT p.isDeleted")
	public List<Promotion> getActivePromotionsByStoreAdminId(Integer adminId);
	
	@Query("SELECT p FROM Promotion p WHERE p.store.admin.id=:adminId AND CURRENT_TIMESTAMP > p.endDate AND NOT p.isDeleted")
	public List<Promotion> getExpiredPromotionsByStoreAdminId(Integer adminId);

	public List<Promotion> findByStoreAdminIdAndIsDeletedFalse(Integer adminId);
	
	@Query("SELECT p.name FROM Promotion p where p.id in :promotionIds")
	public List<String> getPromotionNames(List<Integer> promotionIds);
}
