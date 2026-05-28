package com.infy.grocerysync.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class ProductDTO {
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
	private List<TagDTO> tags;
	
	private LocalDateTime createdAt;

}
