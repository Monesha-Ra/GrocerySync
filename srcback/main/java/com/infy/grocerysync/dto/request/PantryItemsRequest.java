package com.infy.grocerysync.dto.request;

import lombok.Data;

@Data
public class PantryItemsRequest {
	private Integer productId;
	private Integer quantity;
	private String unit;
}
