package com.infy.grocerysync.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.infy.grocerysync.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Data;

@Data
public class BudgetDTO {

	
	    private Long id;

	    private User user;

	    private BigDecimal budgetAmount;

	    private String budgetType;

	    private LocalDateTime createdAt;

	    private LocalDateTime updatedAt;
	
}
