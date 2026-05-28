package com.infy.grocerysync.controller;

import java.time.LocalDate;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.dto.request.BudgetRequestDTO;
import com.infy.grocerysync.dto.response.BudgetResponseDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.service.BudgetService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/budget")
@Validated
public class BudgetController {

    @Autowired
    private BudgetService budgetService;

	 LocalDate startDate;
    LocalDate endDate;

    LocalDate today = LocalDate.now();
    
    
    @PutMapping("/amount")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BudgetResponseDTO> setBudget(
            @Valid @RequestBody BudgetRequestDTO budgetRequestDTO,
            @AuthenticationPrincipal GSUserDetails user) throws GroceryException {

    	
        BudgetResponseDTO result = budgetService.setBudget(user.getId(), budgetRequestDTO);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

   
    @GetMapping("")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BudgetResponseDTO> getBudgetSummary(
            @AuthenticationPrincipal GSUserDetails user) throws GroceryException {

        BudgetResponseDTO result = budgetService.getBudgetSummary(user.getId());
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

}