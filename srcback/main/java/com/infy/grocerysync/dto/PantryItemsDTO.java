package com.infy.grocerysync.dto;

import lombok.Data;

@Data
public class PantryItemsDTO {
	private Integer id;
	private Integer userId;
	private Integer productId;
	private String productName;
	private String category;
	private Integer quantity;
	private String unit;
	private String customItemName;
}
