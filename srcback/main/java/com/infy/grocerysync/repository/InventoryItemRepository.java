package com.infy.grocerysync.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.dto.request.ProductSaleDTO;
import com.infy.grocerysync.dto.request.RawMapDTO;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Product;

@Repository
public interface InventoryItemRepository extends CrudRepository<InventoryItem, Integer> {

	Optional<InventoryItem> findByProductIdAndStoreId(Integer productId, Integer storeId);

	List<InventoryItem> findByStoreId(Integer storeId);

	List<InventoryItem> findByProductId(Integer productId); // new added

//
//	@Query("""
//			    SELECT i FROM InventoryItem i
//			    WHERE i.product.id IN :productIds
//			    AND i.store.id IN :storeIds
//			""")


	List<InventoryItem> findByPromotion_IdIsNotNull();

	List<InventoryItem> findByStoreIdAndPromotionIsNull(Integer storeId);

	List<InventoryItem> findByStoreIdAndPromotionIsNotNull(Integer storeId);

	List<InventoryItem> findByPromotionId(Integer promotionId);

	@Query("""
			SELECT ii.id FROM InventoryItem ii LEFT JOIN PurchaseListItem pli
			ON ii.id=pli.inventoryItem.id AND pli.createdAt >= :prevWeek
			WHERE ii.store.id=:storeId AND ii.promotion IS NULL
			GROUP BY ii.id
			ORDER BY COUNT(pli.id) ASC
			LIMIT 3
			""")
	List<Integer> findLowSalesIds(Integer storeId, LocalDateTime prevWeek);

	@Query("""
			SELECT ii.id FROM InventoryItem ii
			WHERE ii.store.id=:storeId AND ii.stock > :threshold AND ii.stockUpdatedAt < :prevWeek AND ii.promotion IS NULL
			ORDER BY ii.stock DESC
			LIMIT 3
			""")
	List<Integer> findOldHighStockIds(Integer storeId, Integer threshold, LocalDateTime prevWeek);

	@Query("""
			    SELECT i FROM InventoryItem i
			    WHERE i.product.id IN :productIds
			    AND i.store.id IN :storeIds
			""")
	List<InventoryItem> findByProductIdInAndStoreIdIn(@Param("productIds") List<Integer> productIds,
			@Param("storeIds") List<Integer> storeIds);

	@Query("""
			SELECT i FROM InventoryItem i
			   WHERE i.product.id IN :productIds
			   AND i.stock > 0
			   ORDER BY i.price ASC
			""")
	List<InventoryItem> findAvailableByProductIds(@Param("productIds") List<Integer> productIds);

	Optional<InventoryItem> findFirstByProductOrderByPriceAsc(Product product);

	List<InventoryItem> findBySustainabilityScoreGreaterThanEqual(Integer minScore);

	@Query("SELECT i FROM InventoryItem i JOIN FETCH i.product p WHERE i.product.id = :productId AND i.id <> :inventoryId")
	List<InventoryItem> findAlternatives(@Param("productId") Integer productId,
			@Param("inventoryId") Integer inventoryId);

//	@Query("""
//			SELECT SUM(pli.priceAtPurchase * pli.quantity)
//			FROM PurchaseListItem pli LEFT JOIN InventoryItem ii on pli.inventoryItem.id=ii.id AND pli.appliedPromotion IS NOT NULL
//			WHERE ii.store.id=:storeId AND DATE(pli.createdAt) BETWEEN :start AND :end
//			""")
//	Integer findTotalSalesWithPromotion(Integer storeId, LocalDate start, LocalDate end);
//
//	@Query("""
//			SELECT SUM(pli.priceAtPurchase * pli.quantity)
//			FROM PurchaseListItem pli LEFT JOIN InventoryItem ii on pli.inventoryItem.id=ii.id AND pli.appliedPromotion IS NULL
//			WHERE ii.store.id=:storeId AND DATE(pli.createdAt) BETWEEN :start AND :end
//			""")
//	Integer findTotalSalesWithoutPromotion(Integer storeId, LocalDate start, LocalDate end);
//	
	
	@Query("""
	           SELECT COALESCE(SUM(pli.priceAtPurchase * pli.quantity), 0)
	           FROM PurchaseListItem pli LEFT JOIN InventoryItem ii on pli.inventoryItem.id=ii.id AND pli.appliedPromotion IS NOT NULL
	           WHERE ii.store.id=:storeId AND DATE(pli.createdAt) BETWEEN :start AND :end
	           """)
	   Integer findTotalSalesWithPromotion(Integer storeId, LocalDate start, LocalDate end);

	   @Query("""
	           SELECT COALESCE(SUM(pli.priceAtPurchase * pli.quantity), 0)
	           FROM PurchaseListItem pli LEFT JOIN InventoryItem ii on pli.inventoryItem.id=ii.id AND pli.appliedPromotion IS NULL
	           WHERE ii.store.id=:storeId AND DATE(pli.createdAt) BETWEEN :start AND :end
	           """)
	   Integer findTotalSalesWithoutPromotion(Integer storeId, LocalDate start, LocalDate end);
	   
	@Query("""
			SELECT new com.infy.grocerysync.dto.request.RawMapDTO(MONTH(pli.createdAt) _month,SUM(pli.priceAtPurchase * pli.quantity) revenue) 
			FROM PurchaseListItem pli LEFT JOIN InventoryItem ii 
			on pli.inventoryItem.id=ii.id 
			WHERE ii.store.id=:storeId GROUP BY _month
			""")
	List<RawMapDTO> findMonthlySales(Integer storeId);

	@Query("""
			select avg(p.revenue) result from
			(select pl.id id,sum(pli.quantity * pli.priceAtPurchase) revenue
			from PurchaseList pl inner join  PurchaseListItem pli on pl.id=pli.purchaseList.id
			left join InventoryItem ii on pli.inventoryItem.id=ii.id
			where ii.store.id=:storeId and date(pl.createdAt) between :start and :end
			group by pl.id) p
			""")
	Double findAveragePerPurchaseList(Integer storeId, LocalDate start, LocalDate end);

	@Query("""
			select new com.infy.grocerysync.dto.request.RawMapDTO(p.name,sum(pli.quantity) _quantity)
			from InventoryItem ii inner join PurchaseListItem pli on ii.id=pli.inventoryItem.id
			inner join product p on p.id=ii.product.id
			where ii.store.id=:storeId
			and date(pli.createdAt) between :start and :end
			group by ii.id order by _quantity desc limit 5
			""")
	List<RawMapDTO> findPopularItemsByQuantity(Integer storeId, LocalDate start, LocalDate end);

	@Query("""
			select new com.infy.grocerysync.dto.request.RawMapDTO(p.name,sum(pli.quantity) _quantity)
			from InventoryItem ii inner join PurchaseListItem pli on ii.id=pli.inventoryItem.id
			inner join product p on p.id=ii.product.id
			where ii.store.id=:storeId and pli.appliedPromotion is not null
			and date(pli.createdAt) between :start and :end
			group by ii.id order by _quantity desc limit 5
			""")
	List<RawMapDTO> findPromotedPopularItemsByQuantity(Integer storeId, LocalDate start, LocalDate end);

	@Query("""
			select new com.infy.grocerysync.dto.request.RawMapDTO(p.name,sum(pli.quantity) _quantity)
			from InventoryItem ii inner join PurchaseListItem pli on ii.id=pli.inventoryItem.id
			inner join product p on p.id=ii.product.id
			where ii.store.id=:storeId and pli.appliedPromotion is null
			and date(pli.createdAt) between :start and :end
			group by ii.id order by _quantity desc limit 5
			""")
	List<RawMapDTO> findUnpromotedPopularItemsByQuantity(Integer storeId, LocalDate start, LocalDate end);

	@Query("""
			select new com.infy.grocerysync.dto.request.RawMapDTO(p.name,sum(pli.quantity * pli.priceAtPurchase) _revenue)
			from InventoryItem ii inner join PurchaseListItem pli on ii.id=pli.inventoryItem.id
			inner join product p on p.id=ii.product.id
			where ii.store.id=:storeId
			and date(pli.createdAt) between :start and :end
			group by ii.id order by _revenue desc limit 5
			""")
	List<RawMapDTO> findPopularItemsByRevenue(Integer storeId, LocalDate start, LocalDate end);

	@Query("""
			select new com.infy.grocerysync.dto.request.RawMapDTO(p.name,sum(pli.quantity * pli.priceAtPurchase) _revenue)
			from InventoryItem ii inner join PurchaseListItem pli on ii.id=pli.inventoryItem.id
			inner join product p on p.id=ii.product.id
			where ii.store.id=:storeId and pli.appliedPromotion is not null
			and date(pli.createdAt) between :start and :end
			group by ii.id order by _revenue desc limit 5
			""")
	List<RawMapDTO> findPromotedPopularItemsByRevenue(Integer storeId, LocalDate start, LocalDate end);

	@Query("""
			select new com.infy.grocerysync.dto.request.RawMapDTO(p.name,sum(pli.quantity * pli.priceAtPurchase) _revenue)
			from InventoryItem ii inner join PurchaseListItem pli on ii.id=pli.inventoryItem.id
			inner join product p on p.id=ii.product.id
			where ii.store.id=:storeId and pli.appliedPromotion is null
			and date(pli.createdAt) between :start and :end
			group by ii.id order by _revenue desc limit 5
			""")
	List<RawMapDTO> findUnpromotedPopularItemsByRevenue(Integer storeId, LocalDate start, LocalDate end);
	
	@Query("""
			select new com.infy.grocerysync.dto.request.RawMapDTO(hour(pli.createdAt) _hour,count(pli.id) _count)
			from PurchaseListItem pli inner join InventoryItem ii 
			on ii.id=pli.inventoryItem.id 
			where ii.store.id=:storeId and date(pli.createdAt) between :start and :end 
			group by _hour order by _count desc limit 5
			""")
	List<RawMapDTO> findPeakShoppingHours(Integer storeId,LocalDate start,LocalDate end);
	
	@Query("""
			select new com.infy.grocerysync.dto.request.RawMapDTO(dayname(pli.createdAt) _day,count(pli.id) _count)
			from PurchaseListItem pli inner join InventoryItem ii 
			on ii.id=pli.inventoryItem.id 
			where ii.store.id=:storeId and date(pli.createdAt) between :start and :end 
			group by _day order by _count desc
			""")
	List<RawMapDTO> findPeakShoppingDay(Integer storeId,LocalDate start,LocalDate end);
	
	@Query("""
			select new com.infy.grocerysync.dto.request.RawMapDTO(date(pli.createdAt) _date,sum(pli.quantity * pli.priceAtPurchase) _revenue)
			from PurchaseListItem pli inner join InventoryItem ii on ii.id=pli.inventoryItem.id 
			where ii.store.id=:storeId and 
			date(pli.createdAt) between :start and :end
			group by _date
			""")
	List<RawMapDTO> findDailySales(Integer storeId,LocalDate start,LocalDate end);
	
	@Query("""
			select new com.infy.grocerysync.dto.request.RawMapDTO(date(pli.createdAt) _date,sum(pli.quantity * pli.priceAtPurchase) _revenue)
			from PurchaseListItem pli inner join InventoryItem ii on ii.id=pli.inventoryItem.id 
			where ii.store.id=:storeId and pli.appliedPromotion.id is not null and 
			date(pli.createdAt) between :start and :end
			group by _date
			""")
	List<RawMapDTO> findDailySalesWithPromotion(Integer storeId,LocalDate start,LocalDate end);
	
	@Query("""
			select new com.infy.grocerysync.dto.request.RawMapDTO(date(pli.createdAt) _date,sum(pli.quantity * pli.priceAtPurchase) _revenue)
			from PurchaseListItem pli inner join InventoryItem ii on ii.id=pli.inventoryItem.id 
			where ii.store.id=:storeId and pli.appliedPromotion.id is null and 
			date(pli.createdAt) between :start and :end
			group by _date
			""")
	List<RawMapDTO> findDailySalesWithoutPromotion(Integer storeId,LocalDate start,LocalDate end);
	
	@Query("""
			select avg(r._revenue) _average from 
			(select ii.store.id _storeId,sum(pli.quantity * pli.priceAtPurchase) _revenue 
			from InventoryItem ii inner join PurchaseListItem pli on ii.id=pli.inventoryItem.id 
			where ii.store.id <> 4002
			group by ii.store.id) r
			""")
	Double findGlobalAverageSale();
	
	@Query("""
			select new com.infy.grocerysync.dto.request.ProductSaleDTO(p.id,p.name,sum(pli.quantity) quantity,sum(pli.quantity * pli.priceAtPurchase) sale)
			from InventoryItem ii inner join PurchaseListItem pli on pli.inventoryItem.id=ii.id 
			inner join Product p on p.id=ii.product.id 
			where date(pli.createdAt) between :start and :end and ii.store.id=:storeId group by ii.id
			""")
	List<ProductSaleDTO> findPerProductSales(Integer storeId,LocalDate start,LocalDate end);

}
