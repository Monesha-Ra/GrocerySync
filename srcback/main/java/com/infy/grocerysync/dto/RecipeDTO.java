package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class RecipeDTO {
	private Integer id;
	private String name;
	private String description;
	private String ingredients;
	private String nutritionInfo;
	private Integer prepTime;
	private Integer servings;
	private String recipeSteps;
	private LocalDateTime createdAt;
}
