package com.infy.grocerysync.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Recipe {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String name;
	private String description;
	
	@Column(columnDefinition = "TEXT")
	private String ingredients;
	private String nutritionInfo;
	private Integer prepTime;
	private Integer servings;
	
	@Column(name = "recipe_steps", columnDefinition = "TEXT")
	private String recipeSteps;
	
	@CreationTimestamp
	private LocalDateTime createdAt;
}
