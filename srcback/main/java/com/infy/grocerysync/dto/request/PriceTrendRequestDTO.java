package com.infy.grocerysync.dto.request;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class PriceTrendRequestDTO {
	@JsonProperty("productId")
	private Integer productId;
	
	@JsonProperty("storeIds")
	private List<Integer> storeIds;
}
