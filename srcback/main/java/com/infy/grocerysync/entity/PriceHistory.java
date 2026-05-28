package com.infy.grocerysync.entity;

import java.time.LocalDateTime;

import com.infy.grocerysync.model.PriceChangeType;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;


@Entity
@Data
public class PriceHistory {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer id;
	private Integer price;
	private LocalDateTime recordedAt;
	@Enumerated(EnumType.STRING)
	private PriceChangeType type;
	
	@ManyToOne
	@JoinColumn(name="inventory_item_id")
	private	InventoryItem inventoryItem;
	
	
	
	
}


