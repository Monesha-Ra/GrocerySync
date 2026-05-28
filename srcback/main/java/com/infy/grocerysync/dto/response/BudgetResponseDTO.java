package com.infy.grocerysync.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.infy.grocerysync.dto.StorePriceDTO;
import com.infy.grocerysync.model.BudgetType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import com.infy.grocerysync.model.BudgetType;

@Data
public class BudgetResponseDTO {
	private BigDecimal budgetAmount;     // Total budget
    private BigDecimal spentAmount;      // Amount spent so far
    private BigDecimal remainingBudget;  // Remaining budget
    private BudgetType budgetType;    
    
}