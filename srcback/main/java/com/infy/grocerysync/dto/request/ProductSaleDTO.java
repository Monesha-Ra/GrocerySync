package com.infy.grocerysync.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductSaleDTO {
	private Integer id;
	private String name;
	private Long quantity;
	private Double sale;
}
