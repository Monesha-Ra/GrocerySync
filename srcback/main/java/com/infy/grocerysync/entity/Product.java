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
import jakarta.persistence.JoinColumns;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.Data;

@Entity
@Data
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String name;
	private String description;
	private String category;
	private String subCategory;
	private String brand;
	private String nutritionInformation;
	private String allergenWarnings;
	private String ingredientsList;
	private Integer health_score;
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="product_tag",
	joinColumns=@JoinColumn(name="product_id"),
	inverseJoinColumns=@JoinColumn(name="tag_id")
			)
	private List<Tag> tags;
	
	
	@CreationTimestamp
	private LocalDateTime createdAt;


}
