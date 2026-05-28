package com.infy.grocerysync.service;

import java.util.List;

import com.infy.grocerysync.dto.response.ProdSuggestionDTO;

public interface ProdSuggestionService {
	List<ProdSuggestionDTO> getCategorizedSuggestions(Integer userId);
}
