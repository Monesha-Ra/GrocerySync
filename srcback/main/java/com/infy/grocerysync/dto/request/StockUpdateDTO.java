package com.infy.grocerysync.dto.request;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StockUpdateDTO {
	private Integer rowNum;
	@NotNull(message = "{stock_update.product_id.notnull}")
	private Integer productId;
	
	@Min(value = 1, message = "{stock_update.stock.min}")
	private Integer stock;
	
	@Min(value = 1, message = "{stock_update.price.min}")
	private Integer price;
	private Boolean isValid;
	private List<String> errors;
}
