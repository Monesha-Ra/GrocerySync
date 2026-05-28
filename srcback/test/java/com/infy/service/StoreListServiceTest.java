package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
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
import com.infy.grocerysync.dto.StoreDTO;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.StoreListRepository;
import com.infy.grocerysync.service.StoreListServiceImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("Store List Service Layer Unit Tests")
class StoreListServiceTest {

   @Mock
   private StoreListRepository storelistRepo;

   @InjectMocks
   private StoreListServiceImpl storeListService;

   private Store storeTarget;
   private Store storeWalmart;

   @BeforeEach
   void setUp() {
       // Build actual entity records leveraging your existing TestDataFactory
       storeTarget = TestDataFactory.InventoryService.createStore(4000, "Target", null);
       storeTarget.setLocation("Downtown"); // Match fields present in StoreDTO
       
       storeWalmart = TestDataFactory.InventoryService.createStore(4001, "Walmart", null);
       storeWalmart.setLocation("Uptown");
   }

   @Nested
   @DisplayName("Feature: Fetch All Available Retail Stores")
   class GetAllStoresTest {

       @Nested
       @DisplayName("Scenario Chain: Successful Executions")
       class ValidScenariosTest {

           @Test
           @DisplayName("Should return a collection of StoreDTO objects mapped successfully when stores exist in the database")
           void getAllStores_Success_ReturnsMappedStoreDTOList() throws GroceryException {

               List<Store> simulatedDbStores = List.of(storeTarget, storeWalmart);
               when(storelistRepo.findAll()).thenReturn(simulatedDbStores);

               List<StoreDTO> actualStores = storeListService.getAllStores();

               assertNotNull(actualStores);
               assertEquals(2, actualStores.size());
               
               StoreDTO targetDTO = actualStores.get(0);
               assertEquals(4000, targetDTO.getId());
               assertEquals("Target", targetDTO.getName());
               assertEquals("Downtown", targetDTO.getLocation());

               StoreDTO walmartDTO = actualStores.get(1);
               assertEquals(4001, walmartDTO.getId());
               assertEquals("Walmart", walmartDTO.getName());
               assertEquals("Uptown", walmartDTO.getLocation());

               verify(storelistRepo).findAll();
           }
       }

       @Nested
       @DisplayName("Scenario Chain: Exception and Error Handling Triggers")
       class InvalidScenariosTest {

           @Test
           @DisplayName("Should throw a GroceryException when the underlying repository collection is completely empty")
           void getAllStores_Failure_ThrowsExceptionWhenNoStoresExist() {
               when(storelistRepo.findAll()).thenReturn(Collections.emptyList());

               GroceryException ex = assertThrows(GroceryException.class,
                   () -> storeListService.getAllStores());

               assertEquals("No Stores Available", ex.getMessage());
               verify(storelistRepo).findAll();
           }

           @Test
           @DisplayName("Should throw a GroceryException when the underlying repository layer returns a null array reference")
           void getAllStores_Failure_ThrowsExceptionWhenRepositoryReturnsNull() {
               when(storelistRepo.findAll()).thenReturn(null);

               assertThrows(NullPointerException.class,
                   () -> storeListService.getAllStores());
               
               verify(storelistRepo).findAll();
           }
       }
   }
}



