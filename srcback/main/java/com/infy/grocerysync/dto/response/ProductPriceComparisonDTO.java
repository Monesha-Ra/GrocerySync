package com.infy.grocerysync.dto.response;

import java.util.List;

import com.infy.grocerysync.dto.StorePriceDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class ProductPriceComparisonDTO {

	   private Integer productId;
	    private String productName;
	    private String unit;
	    private List<StorePriceDTO> prices;
}
