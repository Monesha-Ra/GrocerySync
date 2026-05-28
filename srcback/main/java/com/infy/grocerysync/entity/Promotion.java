package com.infy.grocerysync.entity;

import java.time.LocalDateTime;

import com.infy.grocerysync.model.PromotionType;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Promotion {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String name;
	@Enumerated(EnumType.STRING)
	private PromotionType type;
	private Double percentage;
	private String description;
	private Boolean isSeasonal;
	private Boolean isDeleted;
	@ManyToOne
	@JoinColumn(name="store_id")
	private Store store;

	
	private LocalDateTime startDate;
	private LocalDateTime endDate;

}