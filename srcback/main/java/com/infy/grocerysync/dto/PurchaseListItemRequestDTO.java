package com.infy.grocerysync.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseListItemRequestDTO {
	private Integer productId;
	private Integer storeId;
	private Double priceAtPurchase;
	private Integer quantity;
}
