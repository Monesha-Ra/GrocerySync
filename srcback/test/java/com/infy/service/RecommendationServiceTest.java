package com.infy.service;

import com.infy.grocerysync.dto.AlternativeProductDTO;
import com.infy.grocerysync.entity.*;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.BudgetType;
import com.infy.grocerysync.repository.*;
import com.infy.grocerysync.service.BudgetService;
import com.infy.grocerysync.service.RecommendationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RecommendationServiceTest {

   @Mock private ShoppingListItemRepository shoppingListItemRepository;
   @Mock private InventoryItemRepository inventoryItemRepository;
   @Mock private ProductRepository productRepository;
   @Mock private BudgetRepository budgetRepository;
   @Mock private BudgetService budgetService;
   @Mock private UserRepository userRepository;

   @InjectMocks
   private RecommendationServiceImpl recommendationService;

   private User user;
   private Product product;
   private ShoppingListItem shoppingListItem;
   private Budget budget;
   private InventoryItem inventoryItem;

   @BeforeEach
   void setUp() {
       user = new User();
       user.setId(1);

       product = new Product();
       product.setId(10);
       product.setName("Tomato");
       product.setSubCategory("Vegetable");

       shoppingListItem = new ShoppingListItem();
       shoppingListItem.setId(1);
       shoppingListItem.setProduct(product);
       shoppingListItem.setQuantity(2); // quantity = 2

       budget = new Budget();
       budget.setId(1L);
       budget.setUser(user);
       budget.setBudgetType(BudgetType.WEEKLY);

       inventoryItem = new InventoryItem();
       inventoryItem.setId(1);
       inventoryItem.setProduct(product);
       inventoryItem.setPrice(10); // price = 10, cartTotal = 2 * 10 = 20
       inventoryItem.setStock(50);
   }

   @Test
   void testGetRecommendations_Valid_WithinBudget() throws GroceryException {
       BigDecimal remainingBudget = new BigDecimal("100.00");

       when(shoppingListItemRepository.findByShoppingListId(1)).thenReturn(List.of(shoppingListItem));
       when(userRepository.findById(1)).thenReturn(Optional.of(user));
       when(budgetRepository.findByUser(user)).thenReturn(Optional.of(budget));
       when(budgetService.getRemainingBudget(user, BudgetType.WEEKLY, null)).thenReturn(remainingBudget);
       when(inventoryItemRepository.findFirstByProductOrderByPriceAsc(product))
               .thenReturn(Optional.of(inventoryItem))
               .thenReturn(Optional.of(inventoryItem));

       RecommendationResponseDTO result = recommendationService.getRecommendations(
               new BigDecimal("20"), 1, 1);

       assertNotNull(result);
       assertEquals(new BigDecimal("20"), result.getCartTotal()); // 2 * 10
       assertEquals(remainingBudget, result.getRemainingBudget());
       assertTrue(result.getAlternatives().isEmpty());
   }

   @Test
   void testGetRecommendations_Valid_EmptyShoppingList() throws GroceryException {
       BigDecimal remainingBudget = new BigDecimal("100.00");

       when(shoppingListItemRepository.findByShoppingListId(1)).thenReturn(Collections.emptyList());
       when(userRepository.findById(1)).thenReturn(Optional.of(user));
       when(budgetRepository.findByUser(user)).thenReturn(Optional.of(budget));
       when(budgetService.getRemainingBudget(user, BudgetType.WEEKLY, null)).thenReturn(remainingBudget);

       RecommendationResponseDTO result = recommendationService.getRecommendations(
               BigDecimal.ZERO, 1, 1);

       assertNotNull(result);
       assertEquals(BigDecimal.ZERO, result.getCartTotal());
       assertTrue(result.getAlternatives().isEmpty());
   }

   @Test
   void testGetRecommendations_Valid_BudgetExceeded_OutOfStock() throws GroceryException {
       BigDecimal remainingBudget = new BigDecimal("100.00");

       inventoryItem.setStock(0); // triggers OUT_OF_STOCK

       Product similarProduct = new Product();
       similarProduct.setId(11);
       similarProduct.setName("Cherry Tomato");
       similarProduct.setSubCategory("Vegetable");

       InventoryItem similarInv = new InventoryItem();
       similarInv.setId(2);
       similarInv.setProduct(similarProduct);
       similarInv.setPrice(8);
       similarInv.setStock(30);

       when(shoppingListItemRepository.findByShoppingListId(1)).thenReturn(List.of(shoppingListItem));
       when(userRepository.findById(1)).thenReturn(Optional.of(user));
       when(budgetRepository.findByUser(user)).thenReturn(Optional.of(budget));
       when(budgetService.getRemainingBudget(user, BudgetType.WEEKLY, null)).thenReturn(remainingBudget);
       when(inventoryItemRepository.findFirstByProductOrderByPriceAsc(product))
               .thenReturn(Optional.of(inventoryItem))
               .thenReturn(Optional.of(inventoryItem));
       when(productRepository.findBySubCategoryAndIdNot("Vegetable", 10)).thenReturn(List.of(similarProduct));
       when(inventoryItemRepository.findFirstByProductOrderByPriceAsc(similarProduct)).thenReturn(Optional.of(similarInv));

       RecommendationResponseDTO result = recommendationService.getRecommendations(
               BigDecimal.ZERO, 1, 1);

       assertNotNull(result);
       assertFalse(result.getAlternatives().isEmpty());
       assertEquals("OUT_OF_STOCK", result.getAlternatives().get(10).get(0).getReason());
       assertEquals("Cherry Tomato", result.getAlternatives().get(10).get(0).getProductName());
   }

   @Test
   void testGetRecommendations_Valid_BudgetExceeded_CheaperAlternative() throws GroceryException {
       BigDecimal remainingBudget = new BigDecimal("10.00"); // cartTotal 20 > 10 → exceeded

       Product similarProduct = new Product();
       similarProduct.setId(11);
       similarProduct.setName("Cherry Tomato");
       similarProduct.setSubCategory("Vegetable");

       InventoryItem cheaperInv = new InventoryItem();
       cheaperInv.setId(2);
       cheaperInv.setProduct(similarProduct);
       cheaperInv.setPrice(5); // cheaper than 10
       cheaperInv.setStock(30);

       when(shoppingListItemRepository.findByShoppingListId(1)).thenReturn(List.of(shoppingListItem));
       when(userRepository.findById(1)).thenReturn(Optional.of(user));
       when(budgetRepository.findByUser(user)).thenReturn(Optional.of(budget));
       when(budgetService.getRemainingBudget(user, BudgetType.WEEKLY, null)).thenReturn(remainingBudget);
       when(inventoryItemRepository.findFirstByProductOrderByPriceAsc(product))
               .thenReturn(Optional.of(inventoryItem))
               .thenReturn(Optional.of(inventoryItem));
       when(productRepository.findBySubCategoryAndIdNot("Vegetable", 10)).thenReturn(List.of(similarProduct));
       when(inventoryItemRepository.findFirstByProductOrderByPriceAsc(similarProduct)).thenReturn(Optional.of(cheaperInv));

       RecommendationResponseDTO result = recommendationService.getRecommendations(
    		   new BigDecimal("20"), 1, 1);

       assertNotNull(result);
       assertFalse(result.getAlternatives().isEmpty());
       assertEquals("CHEAPER", result.getAlternatives().get(10).get(0).getReason());
       assertEquals("Cherry Tomato", result.getAlternatives().get(10).get(0).getProductName());
       assertEquals(5, result.getAlternatives().get(10).get(0).getPrice());
   }

   @Test
   void testGetRecommendations_InValid_UserNotFound() {
       when(shoppingListItemRepository.findByShoppingListId(1)).thenReturn(List.of(shoppingListItem));
       when(userRepository.findById(99)).thenReturn(Optional.empty());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recommendationService.getRecommendations(BigDecimal.ZERO, 1, 99));

       assertEquals("SERVICE.USER_NOT_FOUND", ex.getMessage());
   }

   @Test
   void testGetRecommendations_InValid_BudgetNotFound() {
       when(shoppingListItemRepository.findByShoppingListId(1)).thenReturn(List.of(shoppingListItem));
       when(userRepository.findById(1)).thenReturn(Optional.of(user));
       when(budgetRepository.findByUser(user)).thenReturn(Optional.empty());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> recommendationService.getRecommendations(BigDecimal.ZERO, 1, 1));

       assertEquals("SERVICE.BUDGET_NOT_FOUND", ex.getMessage());
   }
}