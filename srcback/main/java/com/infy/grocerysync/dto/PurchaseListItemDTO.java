package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import lombok.Data;
@Data	
public class PurchaseListItemDTO {

	private Integer id;
//	private PurchaseListDTO purchaseList;

	private InventoryItemDTO inventoryItem;

	private Double priceAtPurchase;

	private PromotionDTO appliedPromotion;
	private Integer quantity;

	private LocalDateTime createdAt;
}