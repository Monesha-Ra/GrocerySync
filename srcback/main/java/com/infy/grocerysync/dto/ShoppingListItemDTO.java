package com.infy.grocerysync.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ShoppingListItemDTO {
	
	private Integer id;
    private ProductDTO product;
    private Integer quantity;
    //private ShoppingListDTO shoppingList;
    
    private Double notificationThreshold;
}
