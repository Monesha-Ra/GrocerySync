package com.infy.grocerysync.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import lombok.Data;


@Entity
@Data
public class PurchaseList {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer id;
	@ManyToOne
	@JoinColumn(name="user_id")
	User user;

	private Double totalAmount;
	
	@OneToMany(fetch=FetchType.LAZY,mappedBy = "purchaseList")
	private List<PurchaseListItem> purchaseListItems;
	@CreationTimestamp
	private LocalDateTime createdAt;

	
	
}







