package com.infy.grocerysync.controller;

import com.infy.grocerysync.dto.InventoryItemDTO;
import com.infy.grocerysync.dto.ProductDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.service.InventoryService;
import com.infy.grocerysync.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sustainability")
public class SustainabilityController {

   private static final String IS_USER = "hasRole('USER')";

   @Autowired
   private InventoryService inventoryService;

   @GetMapping()
   @PreAuthorize(IS_USER)
   public ResponseEntity<List<InventoryItemDTO>> getEcoFriendlyProducts(
           @RequestParam(defaultValue = "50") Integer minScore) throws GroceryException {
       List<InventoryItemDTO> items = inventoryService.getItemsBySustainability(minScore);
       return new ResponseEntity<>(items, HttpStatus.OK);
   }

   @GetMapping("/alternatives/{inventoryId}")
   @PreAuthorize(IS_USER)
   public ResponseEntity<List<InventoryItemDTO>> getEcoAlternatives(
           @PathVariable Integer inventoryId) throws GroceryException {
       List<InventoryItemDTO> alternatives = inventoryService.getEcoFriendlyAlternatives(inventoryId);
       return new ResponseEntity<>(alternatives, HttpStatus.OK);
   }
}