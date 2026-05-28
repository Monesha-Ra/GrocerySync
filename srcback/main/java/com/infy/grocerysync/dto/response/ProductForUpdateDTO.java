package com.infy.grocerysync.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProductForUpdateDTO {
	private Integer productId;
	private String productName;
	private Integer stock;
	private Integer price;
}
