package com.infy.grocerysync.controller;

import java.math.BigDecimal;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.service.RecommendationService;

import lombok.RequiredArgsConstructor;
@RestController
@RequestMapping("/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

	
   private final RecommendationService recommendationService;

   @GetMapping("")
   public ResponseEntity<?> getRecommendations(
           @RequestParam BigDecimal cartTotal,
           @RequestParam Integer shoppingListId,
           
           @AuthenticationPrincipal GSUserDetails user
   ) throws GroceryException {

	   
       return ResponseEntity.ok(
               recommendationService.getRecommendations(cartTotal,
                       shoppingListId,
                       user.getId()
               )
       );
   }
}

