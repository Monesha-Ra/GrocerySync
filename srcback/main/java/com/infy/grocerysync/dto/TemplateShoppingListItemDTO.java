package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class TemplateShoppingListItemDTO {

	 private Integer id;

	   private ProductDTO product;

	   private Integer quantity;

	   private Double notificationThreshold;

	   private LocalDateTime createdAt;
}