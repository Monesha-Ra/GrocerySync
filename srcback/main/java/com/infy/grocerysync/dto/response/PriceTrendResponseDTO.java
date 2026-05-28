package com.infy.grocerysync.dto.response;

import java.util.List;

import lombok.Data;

@Data
public class PriceTrendResponseDTO {
	private Integer storeId;
	private String storeName;
	private List<PricePointDTO> history;
	
	@Data
	public static class PricePointDTO{
		private Integer price;
		//@JsonFormat(shape= JsonFormat.Shape.STRING,pattern ="yyyy-MM-dd HH:mm:ss")
		private String date;
	}
}
