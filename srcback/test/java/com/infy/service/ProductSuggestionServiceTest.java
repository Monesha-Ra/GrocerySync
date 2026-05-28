package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import org.springframework.data.domain.Pageable;

import com.infy.factory.TestDataFactory;
import com.infy.grocerysync.dto.response.ProdSuggestionDTO;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.repository.ProdSuggestionRepository;
import com.infy.grocerysync.service.ProdSuggestionServiceImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("Product Suggestion Service Tests")
class ProductSuggestionServiceTest {

   @Mock
   private ProdSuggestionRepository prodSuggestionRepository;

   @InjectMocks
   private ProdSuggestionServiceImpl prodSuggestionService;

   private Product favProduct1;
   private Product favProduct2;
   private Product newArrivalProduct1;
   private static final Integer USER_ID = 2000;

   @BeforeEach
   void setUp() {
       favProduct1 = TestDataFactory.InventoryService.createProduct(3050, "Organic Spinach");
       favProduct2 = TestDataFactory.InventoryService.createProduct(3051, "Avocado");
       newArrivalProduct1 = TestDataFactory.InventoryService.createProduct(3060, "Almond Milk Yogurt");
   }

   @Nested
   @DisplayName("getCategorizedSuggestions")
   class GetCategorizedSuggestionsTest {

       @Nested
       @DisplayName("Valid Scenarios")
       class ValidScenariosTest {

           @Test
           @DisplayName("Valid: Both categories populated successfully")
           void getCategorizedSuggestions_Valid_BothPopulated() {
               List<Product> mockFavorites = List.of(favProduct1, favProduct2);
               List<Product> mockNewArrivals = List.of(newArrivalProduct1);

               when(prodSuggestionRepository.findFavoriteSuggestions(eq(USER_ID), any(Pageable.class)))
                       .thenReturn(mockFavorites);
               when(prodSuggestionRepository.findNewArrivalSuggestions(eq(USER_ID), any(Pageable.class)))
                       .thenReturn(mockNewArrivals);

               List<ProdSuggestionDTO> result = prodSuggestionService.getCategorizedSuggestions(USER_ID);

               assertNotNull(result);
               assertEquals(2, result.size());

               assertEquals("FAVORITE", result.get(0).getSuggestionLabel());
               assertEquals(2, result.get(0).getProducts().size());

               assertEquals("NEW_ARRIVAL", result.get(1).getSuggestionLabel());
               assertEquals(1, result.get(1).getProducts().size());
           }

           @Test
           @DisplayName("Valid: Favorites found but New Arrivals empty")
           void getCategorizedSuggestions_Valid_OnlyFavoritesFound() {
               List<Product> mockFavorites = List.of(favProduct1);

               when(prodSuggestionRepository.findFavoriteSuggestions(eq(USER_ID), any(Pageable.class)))
                       .thenReturn(mockFavorites);
               when(prodSuggestionRepository.findNewArrivalSuggestions(eq(USER_ID), any(Pageable.class)))
                       .thenReturn(Collections.emptyList());

               List<ProdSuggestionDTO> result = prodSuggestionService.getCategorizedSuggestions(USER_ID);

               assertNotNull(result);
               assertEquals(1, result.get(0).getProducts().size());
               assertTrue(result.get(1).getProducts().isEmpty());
           }

           @Test
           @DisplayName("Valid: New Arrivals found but Favorites empty")
           void getCategorizedSuggestions_Valid_OnlyNewArrivalsFound() {
               List<Product> mockNewArrivals = List.of(newArrivalProduct1);

               when(prodSuggestionRepository.findFavoriteSuggestions(eq(USER_ID), any(Pageable.class)))
                       .thenReturn(Collections.emptyList());
               when(prodSuggestionRepository.findNewArrivalSuggestions(eq(USER_ID), any(Pageable.class)))
                       .thenReturn(mockNewArrivals);

               List<ProdSuggestionDTO> result = prodSuggestionService.getCategorizedSuggestions(USER_ID);

               assertNotNull(result);
               assertTrue(result.get(0).getProducts().isEmpty());
               assertEquals(1, result.get(1).getProducts().size());
           }

           @Test
           @DisplayName("Valid: Both lists empty when no records match")
           void getCategorizedSuggestions_Valid_BothListsEmpty() {
               when(prodSuggestionRepository.findFavoriteSuggestions(eq(USER_ID), any(Pageable.class)))
                       .thenReturn(Collections.emptyList());
               when(prodSuggestionRepository.findNewArrivalSuggestions(eq(USER_ID), any(Pageable.class)))
                       .thenReturn(Collections.emptyList());

               List<ProdSuggestionDTO> result = prodSuggestionService.getCategorizedSuggestions(USER_ID);

               assertNotNull(result);
               assertTrue(result.get(0).getProducts().isEmpty());
               assertTrue(result.get(1).getProducts().isEmpty());
           }
       }

       @Nested
       @DisplayName("Invalid and Exception Scenarios")
       class InvalidAndExceptionScenariosTest {

           @Test
           @DisplayName("Invalid: Handles null userId query gracefully")
           void getCategorizedSuggestions_Invalid_NullUserId() {
               when(prodSuggestionRepository.findFavoriteSuggestions(eq(null), any(Pageable.class)))
                       .thenReturn(Collections.emptyList());
               when(prodSuggestionRepository.findNewArrivalSuggestions(eq(null), any(Pageable.class)))
                       .thenReturn(Collections.emptyList());

               List<ProdSuggestionDTO> result = prodSuggestionService.getCategorizedSuggestions(null);

               assertNotNull(result);
               assertEquals(2, result.size());
               verify(prodSuggestionRepository).findFavoriteSuggestions(eq(null), any(Pageable.class));
           }

           @Test
           @DisplayName("Exception: Repository throws runtime exception during query execution")
           void getCategorizedSuggestions_Exception_RepositoryError() {
               when(prodSuggestionRepository.findFavoriteSuggestions(eq(USER_ID), any(Pageable.class)))
                       .thenThrow(new RuntimeException("Database connection timeout"));

               assertThrows(RuntimeException.class,
                   () -> prodSuggestionService.getCategorizedSuggestions(USER_ID));
           }
       }
   }
}