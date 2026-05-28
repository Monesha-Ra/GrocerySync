package com.infy.grocerysync.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.dto.request.DailyPromoUsage;
import com.infy.grocerysync.entity.PurchaseListItem;
import com.infy.grocerysync.entity.User;

@Repository
public interface PurchaseListItemRepository extends CrudRepository<PurchaseListItem, Integer>{
	public List<PurchaseListItem> findByInventoryItemId(Integer inventoryItemId);
	 List<PurchaseListItem> findByPurchaseListUserAndCreatedAtBetween(
		        User user,
		        LocalDateTime start,
		        LocalDateTime end
		    );
	public List<PurchaseListItem> findByAppliedPromotionId(Integer promotionId);
	
	@Query("""
			SELECT
			new com.infy.grocerysync.dto.request.DailyPromoUsage(
				DATE(pli.createdAt) as date,
				CAST(pli.appliedPromotion.id AS LONG) as promotionId,
				COUNT(*) as usage
			)
			FROM PurchaseListItem pli
			WHERE appliedPromotion.id in :promotionIds
			AND DATE(pli.createdAt) BETWEEN :start AND :end
			GROUP BY pli.createdAt,pli.appliedPromotion.id
			ORDER BY pli.createdAt asc
			""")
	public List<DailyPromoUsage> getDailyPromotionUsage(List<Long> promotionIds,LocalDate start,LocalDate end);
	
	public Integer countByDeliveryScheduleId(Integer deliveryScheduleId);
	
	public List<PurchaseListItem> findByInventoryItemStoreAdminIdAndPurchaseListId(Integer adminId,Integer purchaseListId);
	
	public List<PurchaseListItem> findByPurchaseListUserIdAndPurchaseListId(Integer userId,Integer purchaseListId);
	
//	@Query("""
//			SELECT SUM(pli.qty)
//			FROM PurchaseListItem pli INNER JOIN InventoryItem ii ON ii.id=pli.inventoryItem.id
//			GROUP BY ii.id
//			""")
//	public Integer getCounts(Long promotionId);
}





