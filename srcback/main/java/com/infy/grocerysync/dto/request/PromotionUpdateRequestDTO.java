package com.infy.grocerysync.dto.request;

import java.time.LocalDateTime;

import com.infy.grocerysync.model.PromotionType;

import lombok.Data;

@Data
public class PromotionUpdateRequestDTO {
	private String name;
	private LocalDateTime startDate;
	private LocalDateTime endDate;
	private String description;
}
