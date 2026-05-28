package com.infy.grocerysync.dto.request;

import lombok.Data;

@Data
public class PantryCustomRequest {
	private String itemName;
	private Integer quantity;
	private String unit;
}
