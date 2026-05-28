package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.infy.factory.TestDataFactory;
import com.infy.grocerysync.dto.request.PriceComparisonRequestDTO;
import com.infy.grocerysync.dto.response.ProductPriceComparisonDTO;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.Promotion;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.PromotionType;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.service.PriceComparisonServiceImpl;

@ExtendWith(MockitoExtension.class)
class PriceComparisonServiceTest {

   @Mock
   private InventoryItemRepository inventoryRepository;

   @InjectMocks
   private PriceComparisonServiceImpl priceComparisonService;

   private User adminTarget;
   private User adminWalmart;
   private Product productTomato;
   private Product productPotato;
   private Store storeTarget;
   private Store storeWalmart;
   private Promotion promoFlat20;
   private Promotion promoB1G1;

   @BeforeEach
   void setUp() {
       // Set up base users
       adminTarget = TestDataFactory.createUser(1000, "Target Admin", "admin@target.com", 0);
       adminWalmart = TestDataFactory.createUser(1001, "Walmart Admin", "admin@walmart.com", 0);

       // Set up domain products
       productTomato = TestDataFactory.InventoryService.createProduct(3000, "Tomato");
       productPotato = TestDataFactory.InventoryService.createProduct(3001, "Potato");

       // Set up retail stores
       storeTarget = TestDataFactory.InventoryService.createStore(4000, "Target", adminTarget);
       storeWalmart = TestDataFactory.InventoryService.createStore(4001, "Walmart", adminWalmart);

       // Set up different mock promo types
       promoFlat20 = TestDataFactory.PromotionService.createPromotion(9000, "Summer Flat 20", storeTarget, PromotionType.FLAT_DISCOUNT, 20.0);
       promoB1G1 = TestDataFactory.PromotionService.createPromotion(9001, "B1G1 Monsoon", storeWalmart, PromotionType.BUY_1_GET_1, 0.0);
   }

   @Nested
   @DisplayName("comparePrices")
   class ComparePricesTest {

       @Nested
       @DisplayName("Valid Scenarios")
       class ValidScenariosTest {

           @Test
           @DisplayName("Valid: Single product across multiple stores with mixed promo configurations")
           void comparePrices_Valid_SingleProductMultipleStores() throws GroceryException {
               List<Integer> prodIds = List.of(3000);
               List<Integer> storeIds = List.of(4000, 4001);
               PriceComparisonRequestDTO request = new PriceComparisonRequestDTO(prodIds, storeIds);

               InventoryItem itemTarget = TestDataFactory.InventoryService.createInventoryItem(7000, storeTarget, productTomato, 40, 50, promoFlat20);
               InventoryItem itemWalmart = TestDataFactory.InventoryService.createInventoryItem(7001, storeWalmart, productTomato, 42, 100, null);
               
               when(inventoryRepository.findByProductIdInAndStoreIdIn(prodIds, storeIds))
                       .thenReturn(List.of(itemTarget, itemWalmart));

               List<ProductPriceComparisonDTO> result = priceComparisonService.comparePrices(request);

               assertNotNull(result);
               assertEquals(1, result.size());
               
               ProductPriceComparisonDTO comparison = result.get(0);
               assertEquals(3000, comparison.getProductId());
               assertEquals("Tomato", comparison.getProductName());
               assertEquals(2, comparison.getPrices().size());

               // Assert target store metrics (Promoted)
               assertEquals(4000, comparison.getPrices().get(0).getStoreId());
               assertEquals(40, comparison.getPrices().get(0).getPrice());
               assertNotNull(comparison.getPrices().get(0).getPromotion());
               assertEquals(9000, comparison.getPrices().get(0).getPromotion().getId());

               // Assert walmart store metrics (Standard)
               assertEquals(4001, comparison.getPrices().get(1).getStoreId());
               assertEquals(42, comparison.getPrices().get(1).getPrice());
               assertNull(comparison.getPrices().get(1).getPromotion());
           }

           @Test
           @DisplayName("Valid: Multiple products across multiple stores handling matrix grouping constraints")
           void comparePrices_Valid_MultipleProductsMultipleStores() throws GroceryException {
               List<Integer> prodIds = List.of(3000, 3001);
               List<Integer> storeIds = List.of(4000, 4001);
               PriceComparisonRequestDTO request = new PriceComparisonRequestDTO(prodIds, storeIds);

               // Tomato setup
               InventoryItem t1 = TestDataFactory.InventoryService.createInventoryItem(7000, storeTarget, productTomato, 40, 50, null);
               InventoryItem t2 = TestDataFactory.InventoryService.createInventoryItem(7001, storeWalmart, productTomato, 42, 100, null);
               
               // Potato setup
               InventoryItem p1 = TestDataFactory.InventoryService.createInventoryItem(7002, storeTarget, productPotato, 30, 20, null);
               InventoryItem p2 = TestDataFactory.InventoryService.createInventoryItem(7003, storeWalmart, productPotato, 28, 80, promoB1G1);

               when(inventoryRepository.findByProductIdInAndStoreIdIn(prodIds, storeIds))
                       .thenReturn(List.of(t1, t2, p1, p2));

               List<ProductPriceComparisonDTO> result = priceComparisonService.comparePrices(request);

               assertNotNull(result);
               assertEquals(2, result.size()); // Groups out into 2 distinct products

               // Find and assert Tomato grouping blocks
               ProductPriceComparisonDTO tomatoGroup = result.stream().filter(r -> r.getProductId() == 3000).findFirst().orElse(null);
               assertNotNull(tomatoGroup);
               assertEquals("Tomato", tomatoGroup.getProductName());
               assertEquals(2, tomatoGroup.getPrices().size());

               // Find and assert Potato grouping blocks
               ProductPriceComparisonDTO potatoGroup = result.stream().filter(r -> r.getProductId() == 3001).findFirst().orElse(null);
               assertNotNull(potatoGroup);
               assertEquals("Potato", potatoGroup.getProductName());
               assertNotNull(potatoGroup.getPrices().stream().filter(p -> p.getStoreId() == 4001).findFirst().get().getPromotion());
           }

           @Test
           @DisplayName("Valid: Returns empty array matrix gracefully if no matching inventories exist in the repo layer")
           void comparePrices_Valid_NoInventoriesFound() throws GroceryException {
               List<Integer> prodIds = List.of(3000);
               List<Integer> storeIds = List.of(4000);
               PriceComparisonRequestDTO request = new PriceComparisonRequestDTO(prodIds, storeIds);

               when(inventoryRepository.findByProductIdInAndStoreIdIn(prodIds, storeIds))
                       .thenReturn(new ArrayList<>());

               List<ProductPriceComparisonDTO> result = priceComparisonService.comparePrices(request);

               assertNotNull(result);
               assertTrue(result.isEmpty());
           }
       }

       @Nested
       @DisplayName("Invalid Scenarios")
       class InvalidScenariosTest {

           @Test
           @DisplayName("Throws: Exception when productIds object reference parameter is null")
           void comparePrices_Invalid_ProductIdsNull() {
               PriceComparisonRequestDTO request = new PriceComparisonRequestDTO(null, List.of(4000, 4001));

               GroceryException ex = assertThrows(GroceryException.class,
                   () -> priceComparisonService.comparePrices(request));

               assertEquals("Product IDs cannot be empty", ex.getMessage());
               verifyNoInteractions(inventoryRepository);
           }

           @Test
           @DisplayName("Throws: Exception when productIds container mapping is completely empty")
           void comparePrices_Invalid_ProductIdsEmptyList() {
               PriceComparisonRequestDTO request = new PriceComparisonRequestDTO(new ArrayList<>(), List.of(4000));

               GroceryException ex = assertThrows(GroceryException.class,
                   () -> priceComparisonService.comparePrices(request));

               assertEquals("Product IDs cannot be empty", ex.getMessage());
               verifyNoInteractions(inventoryRepository);
           }

           @Test
           @DisplayName("Throws: Exception when storeIds object reference parameter is null")
           void comparePrices_Invalid_StoreIdsNull() {
               PriceComparisonRequestDTO request = new PriceComparisonRequestDTO(List.of(3000), null);

               GroceryException ex = assertThrows(GroceryException.class,
                   () -> priceComparisonService.comparePrices(request));

               assertEquals("Store IDs cannot be empty", ex.getMessage());
               verifyNoInteractions(inventoryRepository);
           }

           @Test
           @DisplayName("Throws: Exception when storeIds container mapping is completely empty")
           void comparePrices_Invalid_StoreIdsEmptyList() {
               PriceComparisonRequestDTO request = new PriceComparisonRequestDTO(List.of(3000), new ArrayList<>());

               GroceryException ex = assertThrows(GroceryException.class,
                   () -> priceComparisonService.comparePrices(request));

               assertEquals("Store IDs cannot be empty", ex.getMessage());
               verifyNoInteractions(inventoryRepository);
           }
       }
   }
}