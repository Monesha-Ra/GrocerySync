package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import com.infy.grocerysync.model.PriceChangeType;

import lombok.Data;

@Data
public class PriceHistoryDTO {
	private Integer id;
	private Integer price;
	private LocalDateTime recordedAt;
	private PriceChangeType type;

	private InventoryItemDTO inventoryItem;

}
