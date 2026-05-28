package com.infy.grocerysync.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.response.ProdSuggestionDTO;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.repository.ProdSuggestionRepository;

@Service
public class ProdSuggestionServiceImpl implements ProdSuggestionService {

   @Autowired
   private ProdSuggestionRepository prodSuggestionRepository;

   @Override
   public List<ProdSuggestionDTO> getCategorizedSuggestions(Integer userId) {
       List<ProdSuggestionDTO> response = new ArrayList<>();

       // 1. Prepare Favorite Suggestions
       List<Product> favorites = prodSuggestionRepository.findFavoriteSuggestions(userId, PageRequest.of(0, 10));
       response.add(new ProdSuggestionDTO(favorites, "FAVORITE"));

       // 2. Prepare New Arrival Suggestions
       List<Product> newArrivals = prodSuggestionRepository.findNewArrivalSuggestions(userId, PageRequest.of(0, 10));
       response.add(new ProdSuggestionDTO(newArrivals, "NEW_ARRIVAL"));

       return response;
   }
}