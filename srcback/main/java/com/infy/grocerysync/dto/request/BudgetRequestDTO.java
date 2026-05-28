package com.infy.grocerysync.dto.request;

import java.math.BigDecimal;

import com.infy.grocerysync.model.BudgetType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BudgetRequestDTO {

	private BigDecimal budgetAmount;   // e.g., 200.00
    private BudgetType budgetType;  
    
}
