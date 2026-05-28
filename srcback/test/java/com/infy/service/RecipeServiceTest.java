package com.infy.service;

import com.infy.grocerysync.dto.PantryItemsDTO;
import com.infy.grocerysync.dto.RecipeDTO;
import com.infy.grocerysync.dto.request.PantryCustomRequest;
import com.infy.grocerysync.dto.request.PantryItemsRequest;
import com.infy.grocerysync.entity.PantryItems;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.Recipe;
import com.infy.grocerysync.entity.ShoppingListItem;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.*;
import com.infy.grocerysync.service.RecipeServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

   @Mock private RecipeRepository recipeRepository;
   @Mock private PantryRepository pantryRepository;
   @Mock private ShoppingListItemRepository shoppingListItemRepository;
   @Mock private UserRepository userRepository;
   @Mock private ProductRepository productRepository;
   @Mock private ShoppingListRepository shoppingListRepository;

   @InjectMocks
   private RecipeServiceImpl recipeService;

   private User user;
   private Product product;
   private Recipe recipe;

   @BeforeEach
   void setUp() {
       user = new User();
       user.setId(1);

       product = new Product();
       product.setId(10);
       product.setName("Tomato");
       product.setCategory("Vegetable");

       recipe = new Recipe();
       recipe.setId(100);
       recipe.setName("Tomato Soup");
       recipe.setDescription("A simple tomato soup");
       recipe.setIngredients("Tomato, Salt, Water");
       recipe.setNutritionInfo("Cal: 80");
       recipe.setPrepTime(20);
       recipe.setServings(2);
       recipe.setRecipeSteps("Boil and blend.");
   }

   // -------------------------------------------------------------------------
   // searchByIngredient
   // -------------------------------------------------------------------------

   @Test
   void testSearchByIngredient_Valid() throws GroceryException {
       when(recipeRepository.findByIngredient("Tomato")).thenReturn(List.of(recipe));

       List<RecipeDTO> result = recipeService.searchByIngredient("Tomato");

       assertEquals(1, result.size());
       assertEquals(100, result.get(0).getId());
       assertEquals("Tomato Soup", result.get(0).getName());
       assertEquals("A simple tomato soup", result.get(0).getDescription());
       assertEquals(20, result.get(0).getPrepTime());
       assertEquals(2, result.get(0).getServings());
       verify(recipeRepository).findByIngredient("Tomato");
   }

   @Test
   void testSearchByIngredient_InValid() {
       when(recipeRepository.findByIngredient("Garlic")).thenReturn(Collections.emptyList());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recipeService.searchByIngredient("Garlic"));

//       assertEquals("No recipes found for ingredient: Garlic", ex.getMessage());
       assertEquals("Service.RECIPE.RECIPE_NOT_FOUND", ex.getMessage());
   }

   // -------------------------------------------------------------------------
   // getRecipesByShoppingList
   // -------------------------------------------------------------------------

   @Test
   void testGetRecipesByShoppingList_Valid() throws GroceryException {
       ShoppingListItem item = new ShoppingListItem();
       item.setProduct(product);

       when(shoppingListItemRepository.findByShoppingListId(1)).thenReturn(List.of(item));
       when(recipeRepository.findByIngredient("Tomato")).thenReturn(List.of(recipe));

       List<RecipeDTO> result = recipeService.getRecipesByShoppingList(1);

       assertEquals(1, result.size());
       assertEquals(100, result.get(0).getId());
       assertEquals("Tomato Soup", result.get(0).getName());
   }

   @Test
   void testGetRecipesByShoppingList_InValid_EmptyList() {
       when(shoppingListItemRepository.findByShoppingListId(99)).thenReturn(Collections.emptyList());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recipeService.getRecipesByShoppingList(99));

       assertEquals("Service.RECIPE.SHOPPING_LIST_EMPTY", ex.getMessage());
   }

   @Test
   void testGetRecipesByShoppingList_InValid_NoMatchingRecipes() {
       ShoppingListItem item = new ShoppingListItem();
       item.setProduct(product);

       when(shoppingListItemRepository.findByShoppingListId(1)).thenReturn(List.of(item));
       when(recipeRepository.findByIngredient("Tomato")).thenReturn(Collections.emptyList());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recipeService.getRecipesByShoppingList(1));

       assertEquals("Service.RECIPE.SHOPPING_LIST_NO_RECIPES", ex.getMessage());
   }

   @Test
   void testGetRecipesByShoppingList_Deduplication() throws GroceryException {
       Product product2 = new Product();
       product2.setId(11);
       product2.setName("Salt");

       ShoppingListItem item1 = new ShoppingListItem();
       item1.setProduct(product);
       ShoppingListItem item2 = new ShoppingListItem();
       item2.setProduct(product2);

       when(shoppingListItemRepository.findByShoppingListId(1)).thenReturn(List.of(item1, item2));
       when(recipeRepository.findByIngredient("Tomato")).thenReturn(List.of(recipe));
       when(recipeRepository.findByIngredient("Salt")).thenReturn(List.of(recipe));

       List<RecipeDTO> result = recipeService.getRecipesByShoppingList(1);

       assertEquals(1, result.size(), "Duplicate recipe should appear only once");
   }

   // -------------------------------------------------------------------------
   // getRecipesByPantry
   // -------------------------------------------------------------------------

   @Test
   void testGetRecipesByPantry_Valid_ProductItem() throws GroceryException {
       PantryItems pantryItem = new PantryItems();
       pantryItem.setProduct(product);

       when(pantryRepository.findByUserId(1)).thenReturn(List.of(pantryItem));
       when(recipeRepository.findByIngredient("Tomato")).thenReturn(List.of(recipe));

       List<RecipeDTO> result = recipeService.getRecipesByPantry(1);

       assertEquals(1, result.size());
       assertEquals("Tomato Soup", result.get(0).getName());
   }

   @Test
   void testGetRecipesByPantry_Valid_CustomItem() throws GroceryException {
       PantryItems customItem = new PantryItems();
       customItem.setProduct(null);
       customItem.setCustomItemName("Basil");

       when(pantryRepository.findByUserId(1)).thenReturn(List.of(customItem));
       when(recipeRepository.findByIngredient("Basil")).thenReturn(List.of(recipe));

       List<RecipeDTO> result = recipeService.getRecipesByPantry(1);

       assertEquals(1, result.size());
       assertEquals("Tomato Soup", result.get(0).getName());
   }

   @Test
   void testGetRecipesByPantry_Valid_SkipsNullItems() throws GroceryException {
       PantryItems blankItem = new PantryItems();
       blankItem.setProduct(null);
       blankItem.setCustomItemName(null);

       PantryItems validItem = new PantryItems();
       validItem.setProduct(product);

       when(pantryRepository.findByUserId(1)).thenReturn(List.of(blankItem, validItem));
       when(recipeRepository.findByIngredient("Tomato")).thenReturn(List.of(recipe));

       List<RecipeDTO> result = recipeService.getRecipesByPantry(1);

       assertEquals(1, result.size());
   }

   @Test
   void testGetRecipesByPantry_InValid_EmptyPantry() {
       when(pantryRepository.findByUserId(1)).thenReturn(Collections.emptyList());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recipeService.getRecipesByPantry(1));

       assertEquals("Service.RECIPE.PANTRY_EMPTY", ex.getMessage());
   }

   @Test
   void testGetRecipesByPantry_InValid_NoMatchingRecipes() {
       PantryItems pantryItem = new PantryItems();
       pantryItem.setProduct(product);

       when(pantryRepository.findByUserId(1)).thenReturn(List.of(pantryItem));
       when(recipeRepository.findByIngredient("Tomato")).thenReturn(Collections.emptyList());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recipeService.getRecipesByPantry(1));

       assertEquals("Service.RECIPE.PANTRY_NO_RECIPES", ex.getMessage());
   }

   @Test
   void testGetRecipesByPantry_Deduplication() throws GroceryException {
       PantryItems item1 = new PantryItems();
       item1.setProduct(product);

       PantryItems item2 = new PantryItems();
       item2.setCustomItemName("Salt");

       when(pantryRepository.findByUserId(1)).thenReturn(List.of(item1, item2));
       when(recipeRepository.findByIngredient("Tomato")).thenReturn(List.of(recipe));
       when(recipeRepository.findByIngredient("Salt")).thenReturn(List.of(recipe));

       List<RecipeDTO> result = recipeService.getRecipesByPantry(1);

       assertEquals(1, result.size(), "Duplicate recipe should appear only once");
   }

   // -------------------------------------------------------------------------
   // addToPantry
   // -------------------------------------------------------------------------

   @Test
   void testAddToPantry_Valid() throws GroceryException {
       PantryItemsRequest request = new PantryItemsRequest();
       request.setProductId(10);
       request.setQuantity(2);
       request.setUnit("kg");

       when(pantryRepository.findByUserIdAndProductId(1, 10)).thenReturn(Optional.empty());
       when(userRepository.findById(1)).thenReturn(Optional.of(user));
       when(productRepository.findById(10)).thenReturn(Optional.of(product));

       PantryItemsDTO result = recipeService.addToPantry(1, request);

       assertNotNull(result);
       assertEquals("Tomato", result.getProductName());
       assertEquals("Vegetable", result.getCategory());
       assertEquals(2, result.getQuantity());
       assertEquals("kg", result.getUnit());
       verify(pantryRepository).save(any(PantryItems.class));
   }

   @Test
   void testAddToPantry_Valid_ReplacesExistingItem() throws GroceryException {
       PantryItems existing = new PantryItems();
       existing.setUser(user);
       existing.setProduct(product);

       PantryItemsRequest request = new PantryItemsRequest();
       request.setProductId(10);
       request.setQuantity(5);
       request.setUnit("pcs");

       when(pantryRepository.findByUserIdAndProductId(1, 10)).thenReturn(Optional.of(existing));
       when(userRepository.findById(1)).thenReturn(Optional.of(user));
       when(productRepository.findById(10)).thenReturn(Optional.of(product));

       recipeService.addToPantry(1, request);

       verify(pantryRepository).delete(existing);
       verify(pantryRepository).save(any(PantryItems.class));
   }

   @Test
   void testAddToPantry_InValid_UserNotFound() {
       PantryItemsRequest request = new PantryItemsRequest();
       request.setProductId(10);

       when(pantryRepository.findByUserIdAndProductId(99, 10)).thenReturn(Optional.empty());
       when(userRepository.findById(99)).thenReturn(Optional.empty());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recipeService.addToPantry(99, request));

       assertEquals("Service.RECIPE.USER_NOT_FOUND", ex.getMessage());
       verify(pantryRepository, never()).save(any());
   }

   @Test
   void testAddToPantry_InValid_ProductNotFound() {
       PantryItemsRequest request = new PantryItemsRequest();
       request.setProductId(999);

       when(pantryRepository.findByUserIdAndProductId(1, 999)).thenReturn(Optional.empty());
       when(userRepository.findById(1)).thenReturn(Optional.of(user));
       when(productRepository.findById(999)).thenReturn(Optional.empty());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recipeService.addToPantry(1, request));

       assertEquals("Service.RECIPE.PRODUCT_NOT_FOUND", ex.getMessage());
       verify(pantryRepository, never()).save(any());
   }

   // -------------------------------------------------------------------------
   // getPantry
   // -------------------------------------------------------------------------

   @Test
   void testGetPantry_Valid_ProductItem() throws GroceryException {
       PantryItems item = new PantryItems();
       item.setId(1);
       item.setUser(user);
       item.setProduct(product);
       item.setQuantity(3);
       item.setUnit("pcs");

       when(pantryRepository.findByUserId(1)).thenReturn(List.of(item));

       List<PantryItemsDTO> result = recipeService.getPantry(1);

       assertEquals(1, result.size());
       assertEquals(1, result.get(0).getUserId());
       assertEquals(10, result.get(0).getProductId());
       assertEquals("Tomato", result.get(0).getProductName());
       assertEquals("Vegetable", result.get(0).getCategory());
       assertEquals(3, result.get(0).getQuantity());
       assertEquals("pcs", result.get(0).getUnit());
   }

   @Test
   void testGetPantry_Valid_CustomItem() throws GroceryException {
       PantryItems item = new PantryItems();
       item.setId(2);
       item.setUser(user);
       item.setProduct(null);
       item.setCustomItemName("Homemade Jam");
       item.setQuantity(1);
       item.setUnit("jar");

       when(pantryRepository.findByUserId(1)).thenReturn(List.of(item));

       List<PantryItemsDTO> result = recipeService.getPantry(1);

       assertEquals(1, result.size());
       assertEquals("Homemade Jam", result.get(0).getProductName());
       assertEquals("Custom", result.get(0).getCategory());
   }

   @Test
   void testGetPantry_InValid_EmptyPantry() {
       when(pantryRepository.findByUserId(1)).thenReturn(Collections.emptyList());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recipeService.getPantry(1));

       assertEquals("Service.RECIPE.PANTRY_IS_EMPTY", ex.getMessage());
   }

   // -------------------------------------------------------------------------
   // addCustomToPantry
   // -------------------------------------------------------------------------

   @Test
   void testAddCustomToPantry_Valid() throws GroceryException {
       PantryCustomRequest request = new PantryCustomRequest();
       request.setItemName("Oregano");
       request.setQuantity(1);
       request.setUnit("tbsp");

       when(userRepository.findById(1)).thenReturn(Optional.of(user));

       PantryItemsDTO result = recipeService.addCustomToPantry(1, request);

       assertNotNull(result);
       assertEquals("Oregano", result.getProductName());
       assertEquals("Custom", result.getCategory());
       assertEquals(1, result.getQuantity());
       assertEquals("tbsp", result.getUnit());
       verify(pantryRepository).save(any(PantryItems.class));
   }

   @Test
   void testAddCustomToPantry_InValid_UserNotFound() {
       PantryCustomRequest request = new PantryCustomRequest();
       request.setItemName("Oregano");

       when(userRepository.findById(99)).thenReturn(Optional.empty());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recipeService.addCustomToPantry(99, request));

       assertEquals("Service.RECIPE.USER_NOT_FOUND", ex.getMessage());
       verify(pantryRepository, never()).save(any());
   }

   // -------------------------------------------------------------------------
   // removeFromPantry
   // -------------------------------------------------------------------------

   @Test
   void testRemoveFromPantry_Valid() throws GroceryException {
       PantryItems item = new PantryItems();
       item.setId(5);
       item.setUser(user);

       when(pantryRepository.findById(5)).thenReturn(Optional.of(item));

       recipeService.removeFromPantry(1, 5);

       verify(pantryRepository).delete(item);
   }

   @Test
   void testRemoveFromPantry_InValid_ItemNotFound() {
       when(pantryRepository.findById(999)).thenReturn(Optional.empty());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recipeService.removeFromPantry(1, 999));

       assertEquals("Service.RECIPE.PANTRY_ITEM_NOT_FOUND", ex.getMessage());
       verify(pantryRepository, never()).delete(any());
   }

   @Test
   void testRemoveFromPantry_InValid_Unauthorized() {
       User otherUser = new User();
       otherUser.setId(2);

       PantryItems item = new PantryItems();
       item.setId(5);
       item.setUser(otherUser);

       when(pantryRepository.findById(5)).thenReturn(Optional.of(item));

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recipeService.removeFromPantry(1, 5));

       assertEquals("Service.RECIPE.UNAUTHORIZED", ex.getMessage());
       verify(pantryRepository, never()).delete(any());
   }
}
 