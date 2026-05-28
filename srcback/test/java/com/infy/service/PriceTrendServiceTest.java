package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.infy.factory.TestDataFactory;
import com.infy.grocerysync.dto.request.PriceTrendRequestDTO;
import com.infy.grocerysync.dto.response.PriceTrendResponseDTO;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.PriceHistory;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.PriceTrendRepository;
import com.infy.grocerysync.repository.StoreRepository;
import com.infy.grocerysync.service.PriceTrendServiceImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("Price Trend Service Layer Unit Tests")
class PriceTrendServiceTest {

   @Mock
   private PriceTrendRepository priceTrendRepo;

   @Mock
   private StoreRepository storeRepo;

   @InjectMocks
   private PriceTrendServiceImpl priceTrendService;

   private Store storeTarget;
   private Store storeWalmart;
   private Product productTomato;
   private PriceHistory historyPoint1;
   private PriceHistory historyPoint2;

   private static final String STORE_NOT_FOUND = "SERVICE.STORE_NOT_FOUND";

   @BeforeEach
   void setUp() {
       productTomato = TestDataFactory.InventoryService.createProduct(3000, "Tomato");

       storeTarget = TestDataFactory.InventoryService.createStore(4000, "Target", null);
       storeWalmart = TestDataFactory.InventoryService.createStore(4001, "Walmart", null);

       InventoryItem itemTarget = TestDataFactory.InventoryService.createInventoryItem(7000, storeTarget, productTomato, 40, 50, null);

       historyPoint1 = TestDataFactory.PriceTrendService.createPriceHistory(10001, itemTarget, 38, LocalDateTime.of(2026, 5, 10, 12, 0));
       historyPoint2 = TestDataFactory.PriceTrendService.createPriceHistory(10002, itemTarget, 40, LocalDateTime.of(2026, 5, 15, 12, 0));
   }

   @Nested
   class GetPriceTrendTest {

       @Nested
       @DisplayName("Successful Executions")
       class ValidScenariosTest {

           @Test
           @DisplayName("Should return complete history mapping arrays when valid product and store parameters are provided")
           void getPriceTrend_Success_ReturnsFormattedTimelineData() throws GroceryException {
               PriceTrendRequestDTO request = new PriceTrendRequestDTO();
               request.setProductId(3000);
               request.setStoreIds(List.of(4000, 4001));

               when(storeRepo.findById(4000)).thenReturn(Optional.of(storeTarget));
               when(storeRepo.findById(4001)).thenReturn(Optional.of(storeWalmart));
               
               when(priceTrendRepo.findTrend(3000, 4000)).thenReturn(List.of(historyPoint1, historyPoint2));
               when(priceTrendRepo.findTrend(3000, 4001)).thenReturn(Collections.emptyList());

               List<PriceTrendResponseDTO> actual = priceTrendService.getPriceTrend(request);

               assertNotNull(actual);
               assertEquals(2, actual.size());

               // Target Store Metrics Validation Checks
               PriceTrendResponseDTO targetReport = actual.get(0);
               assertEquals("Target", targetReport.getStoreName());
               assertEquals(2, targetReport.getHistory().size());
               assertEquals(38, targetReport.getHistory().get(0).getPrice());
               assertEquals("2026-05-10T12:00", targetReport.getHistory().get(0).getDate());

               // Walmart Store Metrics Validation Checks (No History Fallbacks)
               PriceTrendResponseDTO walmartReport = actual.get(1);
               assertEquals("Walmart", walmartReport.getStoreName());
               assertTrue(walmartReport.getHistory().isEmpty());

               verify(storeRepo).findById(4000);
               verify(storeRepo).findById(4001);
               verify(priceTrendRepo).findTrend(3000, 4000);
               verify(priceTrendRepo).findTrend(3000, 4001);
           }

           @Test
           @DisplayName("Should return empty list immediately without querying repositories if storeIds list is completely empty")
           void getPriceTrend_Success_HandlesEmptyStoreIdsContainer() throws GroceryException {
               PriceTrendRequestDTO request = new PriceTrendRequestDTO();
               request.setProductId(3000);
               request.setStoreIds(new ArrayList<>());

               List<PriceTrendResponseDTO> actual = priceTrendService.getPriceTrend(request);

               assertNotNull(actual);
               assertTrue(actual.isEmpty());
               verifyNoInteractions(storeRepo);
               verifyNoInteractions(priceTrendRepo);
           }

           @Test
           @DisplayName("Should populate an empty history collection when a store exists but has zero recorded price tracking entries")
           void getPriceTrend_Success_ProductHasNoHistoricalData() throws GroceryException {
               PriceTrendRequestDTO request = new PriceTrendRequestDTO();
               request.setProductId(3000);
               request.setStoreIds(List.of(4000));

               when(storeRepo.findById(4000)).thenReturn(Optional.of(storeTarget));
               when(priceTrendRepo.findTrend(3000, 4000)).thenReturn(new ArrayList<>());

               List<PriceTrendResponseDTO> actual = priceTrendService.getPriceTrend(request);

               assertNotNull(actual);
               assertEquals(1, actual.size());
               assertTrue(actual.get(0).getHistory().isEmpty());
           }
       }

       @Nested
       @DisplayName(" Exception and Error Handling Triggers")
       class InvalidScenariosTest {

           @Test
           @DisplayName("Should throw a GroceryException with a 404 message when any provided store ID does not exist")
           void getPriceTrend_Failure_ThrowsExceptionWhenStoreIdNotFound() {
               PriceTrendRequestDTO request = new PriceTrendRequestDTO();
               request.setProductId(3000);
               request.setStoreIds(List.of(4000, 9999)); // 9999 is invalid/non-existent

               when(storeRepo.findById(4000)).thenReturn(Optional.of(storeTarget));
               when(storeRepo.findById(9999)).thenReturn(Optional.empty());
               when(priceTrendRepo.findTrend(3000, 4000)).thenReturn(List.of(historyPoint1));

               GroceryException ex = assertThrows(GroceryException.class,
                   () -> priceTrendService.getPriceTrend(request));

               assertEquals(STORE_NOT_FOUND, ex.getMessage());
               verify(storeRepo).findById(4000);
               verify(storeRepo).findById(9999);
           }

           @Test
           @DisplayName("Should crash with a NullPointerException if the underlying request object template payload is null")
           void getPriceTrend_Failure_ThrowsExceptionOnNullRequestPayload() {
               assertThrows(NullPointerException.class,
                   () -> priceTrendService.getPriceTrend(null));
               
               verifyNoInteractions(storeRepo);
               verifyNoInteractions(priceTrendRepo);
           }
       }
   }
}