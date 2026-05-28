package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import com.infy.grocerysync.model.PromotionType;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PromotionDTO {

	private Integer id;
	@NotNull(message = "{promotion.name.notnull}")
	private String name;
	
	@NotNull(message = "{promotion.type.notnull}")
	private PromotionType type;
	
	private Double percentage;
	private String description;

	private Boolean isSeasonal = false;
	private StoreDTO store;
	
	@NotNull(message = "{promotion.startDate.notnull}")
	@FutureOrPresent(message = "{promotion.startDate.invalid}")
	private LocalDateTime startDate;
	
	@NotNull(message = "{promotion.endDate.notnull}")
	@FutureOrPresent(message = "{promotion.endDate.invalid}")
	private LocalDateTime endDate;

}
