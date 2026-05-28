package com.infy.grocerysync.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.AlternativeProductDTO;
import com.infy.grocerysync.entity.Budget;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.RecommendationResponseDTO;
import com.infy.grocerysync.entity.ShoppingListItem;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.BudgetRepository;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.repository.ProductRepository;
import com.infy.grocerysync.repository.ShoppingListItemRepository;
import com.infy.grocerysync.repository.UserRepository;

import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl
       implements RecommendationService {

	@Autowired
   private final ShoppingListItemRepository shoppingListItemRepository;

	@Autowired
   private final InventoryItemRepository inventoryItemRepository;

	@Autowired
   private final ProductRepository productRepository;

	@Autowired
   private final BudgetRepository budgetRepository;

	@Autowired
   private final BudgetService budgetService;
   
	@Autowired
   private final UserRepository userRepository;

   @Override
   public RecommendationResponseDTO getRecommendations(BigDecimal cart_Total,
           Integer shoppingListId,
           Integer userId
   ) throws GroceryException {

       List<ShoppingListItem> items =
               shoppingListItemRepository
                       .findByShoppingListId(shoppingListId);

     
       

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new GroceryException("SERVICE.USER_NOT_FOUND",HttpStatus.NOT_FOUND));

       Budget budget =
               budgetRepository.findByUser(user)
               .orElseThrow(() ->
                       new GroceryException("SERVICE.BUDGET_NOT_FOUND",HttpStatus.NOT_FOUND));

       BigDecimal remainingBudget =
               budgetService.getRemainingBudget(
                       budget.getUser(),
                       budget.getBudgetType(),
                       null
               );
       
       boolean budgetexceed = cart_Total.compareTo(remainingBudget) >=0;

       Map<Integer, List<AlternativeProductDTO>> result =
               new HashMap<>();

       for (ShoppingListItem item : items) {

           Product product = item.getProduct();

           InventoryItem cheapest =
                   inventoryItemRepository
                           .findFirstByProductOrderByPriceAsc(product)
                           .orElse(null);

           List<AlternativeProductDTO> alternatives =
                   new ArrayList<>();

           /*
            * OUT OF STOCK
            * 
            */
           if (cheapest == null || item.getQuantity()>cheapest.getStock()) {

               List<Product> similarProducts =
                       productRepository
                               .findBySubCategoryAndIdNot(
                                       product.getSubCategory(),
                                       product.getId()
                               );

               for (Product similar : similarProducts) {

                   InventoryItem inv =
                           inventoryItemRepository
                                   .findFirstByProductOrderByPriceAsc(
                                           similar
                                   )
                                   .orElse(null);

                   if (inv != null &&
                           inv.getStock() > 0) {

                       alternatives.add(
                               new AlternativeProductDTO(
                                       similar.getId(),
                                       similar.getName(),
                                       inv.getPrice(),
                                       inv.getStock(),
                                       "OUT_OF_STOCK"
                               )
                       );
                   }

                   if (alternatives.size() == 5) {
                       break;
                   }
               }
           }

           /*
            * CHEAPER ALTERNATIVES
            */
          if (budgetexceed) {

               List<Product> similarProducts =
                       productRepository
                               .findBySubCategoryAndIdNot(
                                       product.getSubCategory(),
                                       product.getId()
                               );

               for (Product similar : similarProducts) {

                   InventoryItem inv =
                           inventoryItemRepository
                                   .findFirstByProductOrderByPriceAsc(
                                           similar
                                   )
                                   .orElse(null);

                   if (inv != null
                           && inv.getStock() > 0
                           && inv.getPrice() < cheapest.getPrice()) {

                       alternatives.add(
                               new AlternativeProductDTO(
                                       similar.getId(),
                                       similar.getName(),
                                       inv.getPrice(),
                                       inv.getStock(),
                                       "CHEAPER"
                               )
                       );
                   }

                   if (alternatives.size() == 5) {
                       break;
                   }
               }
           }

           if (!alternatives.isEmpty()) {
               result.put(product.getId(), alternatives);
           }
       }

       return new RecommendationResponseDTO(
               remainingBudget,
               cart_Total,
               result
       );
   }


}


