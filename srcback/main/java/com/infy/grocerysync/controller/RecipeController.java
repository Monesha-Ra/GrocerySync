package com.infy.grocerysync.controller;
import com.infy.grocerysync.dto.PantryItemsDTO;
import com.infy.grocerysync.dto.RecipeDTO;
import com.infy.grocerysync.dto.request.PantryCustomRequest;
import com.infy.grocerysync.dto.request.PantryItemsRequest;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/recipes")

public class RecipeController {
    private static final String IS_USER = "hasRole('USER')";
    @Autowired
    private RecipeService recipeService;
    @GetMapping("/search")
    @PreAuthorize(IS_USER)

    public ResponseEntity<List<RecipeDTO>> searchRecipes(
            @RequestParam String ingredient) throws GroceryException {
        return new ResponseEntity<>(recipeService.searchByIngredient(ingredient), HttpStatus.OK);
    }

    @GetMapping("/byList/{shoppingListId}")
    @PreAuthorize(IS_USER)
    public ResponseEntity<List<RecipeDTO>> getByShoppingList(
            @PathVariable Integer shoppingListId) throws GroceryException {
        return new ResponseEntity<>(recipeService.getRecipesByShoppingList(shoppingListId), HttpStatus.OK);
    }

    @GetMapping("/byPantry")
    @PreAuthorize(IS_USER)
    public ResponseEntity<List<RecipeDTO>> getByPantry(
            @AuthenticationPrincipal GSUserDetails user) throws GroceryException {
        return new ResponseEntity<>(recipeService.getRecipesByPantry(user.getId()), HttpStatus.OK);
    }

    @PostMapping("/pantry")
    @PreAuthorize(IS_USER)
    public ResponseEntity<PantryItemsDTO> addToPantry(
            @RequestBody PantryItemsRequest request,
            @AuthenticationPrincipal GSUserDetails user) throws GroceryException {
        return new ResponseEntity<>(recipeService.addToPantry(user.getId(), request), HttpStatus.CREATED);
    }

    @GetMapping("/pantry")
    @PreAuthorize(IS_USER)
    public ResponseEntity<List<PantryItemsDTO>> getPantry(
            @AuthenticationPrincipal GSUserDetails user) throws GroceryException {
        return new ResponseEntity<>(recipeService.getPantry(user.getId()), HttpStatus.OK);
    }
    
    @PostMapping("/pantry/custom")
    @PreAuthorize(IS_USER)
    public ResponseEntity<PantryItemsDTO> addCustomToPantry(
            @RequestBody PantryCustomRequest request,
            @AuthenticationPrincipal GSUserDetails user) throws GroceryException {
        return new ResponseEntity<>(recipeService.addCustomToPantry(user.getId(), request), HttpStatus.CREATED);
    }

    @DeleteMapping("/pantry/{pantryItemId}")
    @PreAuthorize(IS_USER)
    public ResponseEntity<String> removeFromPantry(
            @PathVariable Integer pantryItemId,
            @AuthenticationPrincipal GSUserDetails user) throws GroceryException {
        recipeService.removeFromPantry(user.getId(), pantryItemId);
        return new ResponseEntity<>("Pantry item with id " + pantryItemId + " deleted successfully", HttpStatus.OK);
    }

}