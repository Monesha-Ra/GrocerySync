package com.infy.grocerysync.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryItem {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	@ManyToOne
	@JoinColumn(name = "store_id")
	private Store store;
	@ManyToOne
	@JoinColumn(name = "product_id")
	private Product product;
	@ManyToOne
	@JoinColumn(name = "promotion_id")
	private Promotion promotion;
	private Integer price;
	private Integer stock;
	private Float rating;
	@CreationTimestamp
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private LocalDateTime stockUpdatedAt;

	private String packagingType;
	private Boolean isRecyclable;
	private Integer sustainabilityScore;
	private String ecoLabel;
}