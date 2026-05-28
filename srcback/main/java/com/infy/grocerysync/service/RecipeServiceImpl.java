package com.infy.grocerysync.service;
import com.infy.grocerysync.dto.PantryItemsDTO;
import com.infy.grocerysync.dto.RecipeDTO;
import com.infy.grocerysync.dto.request.PantryCustomRequest;
import com.infy.grocerysync.dto.request.PantryItemsRequest;
import com.infy.grocerysync.entity.PantryItems;
import com.infy.grocerysync.entity.Recipe;
import com.infy.grocerysync.entity.ShoppingListItem;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RecipeServiceImpl implements RecipeService {
    @Autowired
    private RecipeRepository recipeRepository;
    @Autowired
    private PantryRepository pantryRepository;
    @Autowired
    private ShoppingListItemRepository shoppingListItemRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ShoppingListRepository shoppingListRepository;
    
    @Override
    public List<RecipeDTO> searchByIngredient(String ingredient) throws GroceryException {
        List<Recipe> recipes = recipeRepository.findByIngredient(ingredient);
        if (recipes.isEmpty()) {
            throw new GroceryException("Service.RECIPE.RECIPE_NOT_FOUND",HttpStatus.NOT_FOUND);
        }
        return recipes.stream().map(this::toRecipeDTO).collect(Collectors.toList());
    }
    
    @Override
    public List<RecipeDTO> getRecipesByShoppingList(Integer shoppingListId) throws GroceryException {
        List<ShoppingListItem> items = shoppingListItemRepository.findByShoppingListId(shoppingListId);
        if (items.isEmpty()) {
            throw new GroceryException("Service.RECIPE.SHOPPING_LIST_EMPTY",HttpStatus.BAD_REQUEST);
        }
        List<RecipeDTO> result = new ArrayList<>();
        for (ShoppingListItem item : items) {
            String productName = item.getProduct().getName();
            List<Recipe> matched = recipeRepository.findByIngredient(productName);
            for (Recipe r : matched) {
                RecipeDTO dto = toRecipeDTO(r);
                if (result.stream().noneMatch(d -> d.getId().equals(dto.getId()))) {
                    result.add(dto);
                }
            }
        }
        if (result.isEmpty()) {
            throw new GroceryException("Service.RECIPE.SHOPPING_LIST_NO_RECIPES",HttpStatus.BAD_REQUEST);
        }
        return result;
    }
    
    @Override
    public List<RecipeDTO> getRecipesByPantry(Integer userId) throws GroceryException {
        List<PantryItems> pantryItems = pantryRepository.findByUserId(userId);
        String productName;
        if (pantryItems.isEmpty()) {
            throw new GroceryException("Service.RECIPE.PANTRY_EMPTY",HttpStatus.BAD_REQUEST);
        }
        List<RecipeDTO> result = new ArrayList<>();
        for (PantryItems item : pantryItems) {
        	if(item.getProduct() != null)
        	{
        		productName = item.getProduct().getName();
        	}
        	else if(item.getCustomItemName() != null)
        	{
        		productName = item.getCustomItemName();
        	}
        	else
        	{
        		continue;
        	}
            List<Recipe> matched = recipeRepository.findByIngredient(productName);
            for (Recipe r : matched) {
                RecipeDTO dto = toRecipeDTO(r);
                if (result.stream().noneMatch(d -> d.getId().equals(dto.getId()))) {
                    result.add(dto);
                }
            }
        }
        if (result.isEmpty()) {
            throw new GroceryException("Service.RECIPE.PANTRY_NO_RECIPES",HttpStatus.BAD_REQUEST);
        }
        return result;
    }

    @Override
    public PantryItemsDTO addToPantry(Integer userId, PantryItemsRequest request) throws GroceryException {
        pantryRepository.findByUserIdAndProductId(userId, request.getProductId())
                .ifPresent(p -> pantryRepository.delete(p));
        PantryItems item = new PantryItems();
        item.setUser(userRepository.findById(userId).orElseThrow(
                () -> new GroceryException("Service.RECIPE.USER_NOT_FOUND",HttpStatus.NOT_FOUND)));
        item.setProduct(productRepository.findById(request.getProductId()).orElseThrow(
                () -> new GroceryException("Service.RECIPE.PRODUCT_NOT_FOUND",HttpStatus.NOT_FOUND)));
        item.setQuantity(request.getQuantity());
        item.setUnit(request.getUnit());
        pantryRepository.save(item);
        return toPantryDTO(item);
    }
    
    @Override
    public List<PantryItemsDTO> getPantry(Integer userId) throws GroceryException {
        List<PantryItems> items = pantryRepository.findByUserId(userId);
        if (items.isEmpty()) {
            throw new GroceryException("Service.RECIPE.PANTRY_IS_EMPTY",HttpStatus.BAD_REQUEST);
        }
        return items.stream().map(this::toPantryDTO).collect(Collectors.toList());
    }
    
    @Override
    public PantryItemsDTO addCustomToPantry(Integer userId, PantryCustomRequest request) throws GroceryException {
    	PantryItems item = new PantryItems();
    	Optional<User> userOpt = userRepository.findById(userId);
    	if(!userOpt.isPresent())
    		throw new GroceryException("Service.RECIPE.USER_NOT_FOUND",HttpStatus.NOT_FOUND);
    	item.setUser(userOpt.get());
    	item.setCustomItemName(request.getItemName());
    	item.setQuantity(request.getQuantity());
    	item.setUnit(request.getUnit());
    	pantryRepository.save(item);
    	return toPantryDTO(item);
    }
    
    @Override
    public void removeFromPantry(Integer userId, Integer pantryItemId) throws GroceryException {
        PantryItems item = pantryRepository.findById(pantryItemId)
                .orElseThrow(() -> new GroceryException("Service.RECIPE.PANTRY_ITEM_NOT_FOUND",HttpStatus.NOT_FOUND));
        if (!item.getUser().getId().equals(userId)) {
            throw new GroceryException("Service.RECIPE.UNAUTHORIZED");
        }
        pantryRepository.delete(item);
    }
    
    private RecipeDTO toRecipeDTO(Recipe r) {
        RecipeDTO dto = new RecipeDTO();
        dto.setId(r.getId());
        dto.setName(r.getName());
        dto.setDescription(r.getDescription());
        dto.setIngredients(r.getIngredients());
        dto.setNutritionInfo(r.getNutritionInfo());
        dto.setPrepTime(r.getPrepTime());
        dto.setServings(r.getServings());
        dto.setRecipeSteps(r.getRecipeSteps());
        dto.setCreatedAt(r.getCreatedAt());
        return dto;
    }

    private PantryItemsDTO toPantryDTO(PantryItems p) {
        PantryItemsDTO dto = new PantryItemsDTO();
        dto.setId(p.getId());
        dto.setUserId(p.getUser().getId());
        if(p.getProduct() != null)
        {
	        dto.setProductId(p.getProduct().getId());
	        dto.setProductName(p.getProduct().getName());
	        dto.setCategory(p.getProduct().getCategory());
        }
        else
        {
        	dto.setProductName(p.getCustomItemName());
        	dto.setCategory("Custom");;
        }
        dto.setQuantity(p.getQuantity());
        dto.setUnit(p.getUnit());
        return dto;
    }
}