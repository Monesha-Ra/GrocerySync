package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryChangeLogDTO {
	private Integer id;
	private Integer productId;
	private String productName;
	private Integer oldPrice;
	private Integer oldStock;
	private Integer newPrice;
	private Integer newStock;
	private LocalDateTime recordedAt;
}