package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.infy.grocerysync.dto.request.BudgetRequestDTO;
import com.infy.grocerysync.dto.response.BudgetResponseDTO;
import com.infy.grocerysync.entity.Budget;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.BudgetType;
import com.infy.grocerysync.repository.BudgetRepository;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.repository.PurchaseListItemRepository;
import com.infy.grocerysync.repository.PurchaseListRepository;
import com.infy.grocerysync.repository.ShoppingListItemRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.service.BudgetServiceImpl;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

   @InjectMocks
   private BudgetServiceImpl service;

   @Mock
   private UserRepository userRepository;

   @Mock
   private BudgetRepository budgetRepository;

   @Mock
   private ShoppingListItemRepository shoppingListItemRepository;

   @Mock
   private InventoryItemRepository inventoryItemRepository;

   @Mock
   private PurchaseListItemRepository purchaseListItemRepository;

   @Mock
   private PurchaseListRepository purchaseListRepository;

   @Test
   void setBudget_success() throws GroceryException {

       User user = new User();
       user.setId(1002);

       BudgetRequestDTO request = new BudgetRequestDTO();

       request.setBudgetAmount(
               BigDecimal.valueOf(10000)
       );

       request.setBudgetType(BudgetType.MONTHLY);

       Budget budget = new Budget();

       when(userRepository.findById(1))
               .thenReturn(Optional.of(user));

       when(budgetRepository.findByUser(user))
               .thenReturn(Optional.of(budget));

       when(purchaseListRepository
               .getTotalSpentByUserAndDateRange(
                       any(),
                       any(),
                       any()
               ))
               .thenReturn(BigDecimal.valueOf(3000));

       BudgetResponseDTO response =
               service.setBudget(1, request);

       assertNotNull(response);

       assertEquals(
               BigDecimal.valueOf(10000),
               response.getBudgetAmount()
       );

       assertEquals(
               BigDecimal.valueOf(3000),
               response.getSpentAmount()
       );

       assertEquals(
               BigDecimal.valueOf(7000),
               response.getRemainingBudget()
       );
   }

   @Test
   void setBudget_newBudgetSuccess() throws GroceryException {

       User user = new User();
       user.setId(1);

       BudgetRequestDTO request = new BudgetRequestDTO();

       request.setBudgetAmount(
               BigDecimal.valueOf(5000)
       );

       request.setBudgetType(BudgetType.WEEKLY);

       when(userRepository.findById(1))
               .thenReturn(Optional.of(user));

       when(budgetRepository.findByUser(user))
               .thenReturn(Optional.empty());

       when(purchaseListRepository
               .getTotalSpentByUserAndDateRange(
                       any(),
                       any(),
                       any()
               ))
               .thenReturn(BigDecimal.valueOf(1000));

       BudgetResponseDTO response =
               service.setBudget(1, request);

       assertNotNull(response);

       assertEquals(
               BigDecimal.valueOf(4000),
               response.getRemainingBudget()
       );
   }

   @Test
   void setBudget_userNotFound() {

       BudgetRequestDTO request =
               new BudgetRequestDTO();

       when(userRepository.findById(1))
               .thenReturn(Optional.empty());

       Exception ex = assertThrows(
               GroceryException.class,
               () -> service.setBudget(1, request)
       );

       assertEquals(
               "SERVICE.USER_NOT_FOUND",
               ex.getMessage()
       );
   }

   @Test
   void setBudget_spentAmountNull() throws GroceryException {

       User user = new User();
       user.setId(1);

       BudgetRequestDTO request =
               new BudgetRequestDTO();

       request.setBudgetAmount(
               BigDecimal.valueOf(8000)
       );

       request.setBudgetType(
               BudgetType.MONTHLY
       );

       when(userRepository.findById(1))
               .thenReturn(Optional.of(user));

       when(budgetRepository.findByUser(user))
               .thenReturn(Optional.of(new Budget()));

       when(purchaseListRepository
               .getTotalSpentByUserAndDateRange(
                       any(),
                       any(),
                       any()
               ))
               .thenReturn(null);

       BudgetResponseDTO response =
               service.setBudget(1, request);

       assertEquals(
               BigDecimal.ZERO,
               response.getSpentAmount()
       );

       assertEquals(
               BigDecimal.valueOf(8000),
               response.getRemainingBudget()
       );
   }

   @Test
   void setBudget_unsupportedBudgetType() {

       User user = new User();
       user.setId(1);

       BudgetRequestDTO request =
               new BudgetRequestDTO();

       request.setBudgetAmount(
               BigDecimal.valueOf(1000)
       );

       request.setBudgetType(null);

       when(userRepository.findById(1))
               .thenReturn(Optional.of(user));

       when(budgetRepository.findByUser(user))
               .thenReturn(Optional.of(new Budget()));

       assertThrows(
               NullPointerException.class,
               () -> service.setBudget(1, request)
       );
   }

   @Test
   void getBudgetSummary_success() throws GroceryException {

       User user = new User();
       user.setId(1);

       Budget budget = new Budget();

       budget.setUser(user);

       budget.setBudgetAmount(
               BigDecimal.valueOf(10000)
       );

       budget.setBudgetType(
               BudgetType.MONTHLY
       );

       when(userRepository.findById(1))
               .thenReturn(Optional.of(user));

       when(budgetRepository.findByUser(user))
               .thenReturn(Optional.of(budget));

       when(purchaseListRepository
               .getTotalSpentByUserAndDateRange(
                       any(),
                       any(),
                       any()
               ))
               .thenReturn(BigDecimal.valueOf(2500));

       BudgetResponseDTO response =
               service.getBudgetSummary(1);

       assertNotNull(response);

       assertEquals(
               BigDecimal.valueOf(2500),
               response.getSpentAmount()
       );

       assertEquals(
               BigDecimal.valueOf(7500),
               response.getRemainingBudget()
       );
   }

   @Test
   void getBudgetSummary_userNotFound() {

       when(userRepository.findById(1))
               .thenReturn(Optional.empty());

       Exception ex = assertThrows(
               GroceryException.class,
               () -> service.getBudgetSummary(1)
       );

       assertEquals(
               "SERVICE.USER_NOT_FOUND",
               ex.getMessage()
       );
   }

   @Test
   void getBudgetSummary_budgetNotFound() {

       User user = new User();
       user.setId(1);

       when(userRepository.findById(1))
               .thenReturn(Optional.of(user));

       when(budgetRepository.findByUser(user))
               .thenReturn(Optional.empty());

       Exception ex = assertThrows(
               GroceryException.class,
               () -> service.getBudgetSummary(1)
       );

       assertEquals(
               "SERVICE.BUDGET_NOT_FOUND",
               ex.getMessage()
       );
   }

   @Test
   void getBudgetSummary_remainingBudgetNegative() throws GroceryException {

       User user = new User();
       user.setId(1);

       Budget budget = new Budget();

       budget.setUser(user);

       budget.setBudgetAmount(
               BigDecimal.valueOf(1000)
       );

       budget.setBudgetType(
               BudgetType.MONTHLY
       );

       when(userRepository.findById(1))
               .thenReturn(Optional.of(user));

       when(budgetRepository.findByUser(user))
               .thenReturn(Optional.of(budget));

       when(purchaseListRepository
               .getTotalSpentByUserAndDateRange(
                       any(),
                       any(),
                       any()
               ))
               .thenReturn(BigDecimal.valueOf(5000));

       BudgetResponseDTO response =
               service.getBudgetSummary(1);

       assertEquals(
               BigDecimal.ZERO,
               response.getRemainingBudget()
       );
   }

   @Test
   void getRemainingBudget_success() throws GroceryException {

       User user = new User();
       user.setId(1);

       Budget budget = new Budget();

       budget.setBudgetAmount(
               BigDecimal.valueOf(10000)
       );

       budget.setBudgetType(
               BudgetType.MONTHLY
       );

       when(budgetRepository.findByUser(user))
               .thenReturn(Optional.of(budget));

       when(purchaseListRepository
               .getTotalSpentByUserAndDateRange(
                       any(),
                       any(),
                       any()
               ))
               .thenReturn(BigDecimal.valueOf(3000));

       BigDecimal result =
               service.getRemainingBudget(
                       user,
                       BudgetType.MONTHLY,
                       LocalDate.now()
               );

       assertEquals(
               BigDecimal.valueOf(7000),
               result
       );
   }

   @Test
   void getRemainingBudget_budgetNotFound() {

       User user = new User();
       user.setId(1);

       when(budgetRepository.findByUser(user))
               .thenReturn(Optional.empty());

       Exception ex = assertThrows(
               GroceryException.class,
               () -> service.getRemainingBudget(
                       user,
                       BudgetType.MONTHLY,
                       LocalDate.now()
               )
       );

       assertEquals(
               "SERVICE.BUDGET_NOT_FOUND",
               ex.getMessage()
       );
   }

   @Test
   void getRemainingBudget_spentMoreThanBudget() throws GroceryException {

       User user = new User();
       user.setId(1);

       Budget budget = new Budget();

       budget.setBudgetAmount(
               BigDecimal.valueOf(2000)
       );

       budget.setBudgetType(
               BudgetType.MONTHLY
       );

       when(budgetRepository.findByUser(user))
               .thenReturn(Optional.of(budget));

       when(purchaseListRepository
               .getTotalSpentByUserAndDateRange(
                       any(),
                       any(),
                       any()
               ))
               .thenReturn(BigDecimal.valueOf(5000));

       BigDecimal result =
               service.getRemainingBudget(
                       user,
                       BudgetType.MONTHLY,
                       LocalDate.now()
               );

       assertEquals(
               BigDecimal.ZERO,
               result
       );
   }

   @Test
   void getRemainingBudget_invalidBudgetType() {

       User user = new User();
       user.setId(1);

       Budget budget = new Budget();

       budget.setBudgetAmount(
               BigDecimal.valueOf(5000)
       );

       when(budgetRepository.findByUser(user))
               .thenReturn(Optional.of(budget));

       assertThrows(
               NullPointerException.class,
               () -> service.getRemainingBudget(
                       user,
                       null,
                       LocalDate.now()
               )
       );
   }

   @Test
   void setBudget_repositoryException() {

       when(userRepository.findById(1))
               .thenThrow(
                       new RuntimeException("Database Error")
               );

       Exception ex = assertThrows(
               RuntimeException.class,
               () -> service.setBudget(
                       1,
                       new BudgetRequestDTO()
               )
       );

       assertEquals(
               "Database Error",
               ex.getMessage()
       );
   }

   @Test
   void getBudgetSummary_repositoryException() {

       when(userRepository.findById(1))
               .thenThrow(
                       new RuntimeException("DB Failure")
               );

       Exception ex = assertThrows(
               RuntimeException.class,
               () -> service.getBudgetSummary(1)
       );

       assertEquals(
               "DB Failure",
               ex.getMessage()
       );
   }

   @Test
   void getRemainingBudget_repositoryException() {

       User user = new User();

       when(budgetRepository.findByUser(user))
               .thenThrow(
                       new RuntimeException("Repository Error")
               );

       Exception ex = assertThrows(
               RuntimeException.class,
               () -> service.getRemainingBudget(
                       user,
                       BudgetType.MONTHLY,
                       LocalDate.now()
               )
       );

       assertEquals(
               "Repository Error",
               ex.getMessage()
       );
   }

   @Test
   void getBudgetSummary_zeroSpentAmount() throws GroceryException {

       User user = new User();
       user.setId(1);

       Budget budget = new Budget();

       budget.setUser(user);

       budget.setBudgetAmount(
               BigDecimal.valueOf(4000)
       );

       budget.setBudgetType(
               BudgetType.MONTHLY
       );

       when(userRepository.findById(1))
               .thenReturn(Optional.of(user));

       when(budgetRepository.findByUser(user))
               .thenReturn(Optional.of(budget));

       when(purchaseListRepository
               .getTotalSpentByUserAndDateRange(
                       any(),
                       any(),
                       any()
               ))
               .thenReturn(BigDecimal.ZERO);

       BudgetResponseDTO response =
               service.getBudgetSummary(1);

       assertEquals(
               BigDecimal.ZERO,
               response.getSpentAmount()
       );

       assertEquals(
               BigDecimal.valueOf(4000),
               response.getRemainingBudget()
       );
   }
}