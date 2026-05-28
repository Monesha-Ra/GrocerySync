package com.infy.grocerysync.dto.request;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PriceComparisonRequestDTO {

	private List<Integer> productIds;
	
	private List<Integer> storeIds;
}
