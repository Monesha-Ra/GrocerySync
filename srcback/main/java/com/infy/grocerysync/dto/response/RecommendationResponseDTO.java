package com.infy.grocerysync.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


import com.infy.grocerysync.dto.AlternativeProductDTO;

import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class RecommendationResponseDTO {

	private BigDecimal remainingBudget;  
	private BigDecimal cartTotal;   
	private Map<Integer, List<AlternativeProductDTO>> recommendations; 
	
}
