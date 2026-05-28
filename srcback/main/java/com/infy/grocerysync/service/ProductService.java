package com.infy.grocerysync.service;

import java.util.List;

import com.infy.grocerysync.dto.ProductDTO;
import com.infy.grocerysync.dto.TagDTO;
import com.infy.grocerysync.exception.GroceryException;

public interface ProductService {
	List<ProductDTO> getAllProducts();
	List<ProductDTO> getProductsByName(String name);
	ProductDTO getProductById(Integer id) throws GroceryException;
	List<ProductDTO> getProductsByCategory(String category);
	List<ProductDTO> filterByTags(Integer tagIds);

	List<ProductDTO> getAlternativeProducts(Integer productId);

	List<ProductDTO> getProductsByIds(List<Integer> ids);

}
