package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class InventoryItemDTO {

	private Integer id;

	private StoreDTO store;

	private ProductDTO product;
	private Integer price;
	private Integer stock;
	private Float rating;
	private PromotionDTO promotion;
	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;
	
	private Boolean isSuggested = false;
	
	private String packagingType;
	private Boolean isRecyclable;
	private Integer sustainabilityScore;
	private String ecoLabel;
	
	private String name;
	private String brand;
	private String category;
	
	private Integer productId;
	private String storeName;

}
