package com.infy.grocerysync.dto.response;

import java.util.List;

import com.infy.grocerysync.entity.Product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProdSuggestionDTO {
	private List<Product> products;
	private String suggestionLabel;
}
