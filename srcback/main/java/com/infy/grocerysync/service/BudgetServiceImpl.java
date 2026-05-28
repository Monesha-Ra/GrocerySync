package com.infy.grocerysync.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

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


@Service
public class BudgetServiceImpl implements BudgetService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private ShoppingListItemRepository shoppingListItemRepository;

    @Autowired
    private InventoryItemRepository inventoryItemRepository;
    
    
    @Autowired
    private PurchaseListItemRepository purchaseListItemRepository;
    
    @Autowired
    private PurchaseListRepository purchaseListRepository;

    /**
     * Set or update the budget for a user.
     * @throws GroceryException 
     * 
     * 
     * 
     */
    
    private BigDecimal getSpentAmountForCurrentPeriod(User user, BudgetType budgetType) throws GroceryException {
    

        return calculateSpentAmount(user, budgetType);
    }

    
    @Override
    public BudgetResponseDTO setBudget(Integer userId, BudgetRequestDTO budgetRequestDTO) throws GroceryException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new GroceryException("SERVICE.USER_NOT_FOUND",HttpStatus.NOT_FOUND));

        Budget budget = budgetRepository.findByUser(user).orElse(new Budget());
        budget.setUser(user);
        budget.setBudgetAmount(budgetRequestDTO.getBudgetAmount());
        budget.setBudgetType(budgetRequestDTO.getBudgetType());

        budgetRepository.save(budget);

        // Calculate spent amount for current period
        BigDecimal spentAmount = getSpentAmountForCurrentPeriod(user, budget.getBudgetType());

        // Calculate remaining budget
        BigDecimal remainingBudget = budget.getBudgetAmount()
                .subtract(spentAmount)
                .max(BigDecimal.ZERO);

        // Build response
        BudgetResponseDTO response = new BudgetResponseDTO();
        response.setBudgetAmount(budget.getBudgetAmount());
        response.setSpentAmount(spentAmount);
        response.setRemainingBudget(remainingBudget);
        response.setBudgetType(budget.getBudgetType());

        return response;
    }


    @Override
    public BudgetResponseDTO getBudgetSummary(Integer userId) throws GroceryException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new GroceryException("SERVICE.USER_NOT_FOUND",HttpStatus.NOT_FOUND));

        Budget budget = budgetRepository.findByUser(user)
                .orElseThrow(() -> new GroceryException("SERVICE.BUDGET_NOT_FOUND",HttpStatus.NOT_FOUND));


        return buildBudgetSummary(budget );
    }

  
    private BudgetResponseDTO buildBudgetSummary(Budget budget) throws GroceryException {
    	
        BigDecimal spentAmount = calculateSpentAmount(
                budget.getUser(),
                budget.getBudgetType()
        );

        BigDecimal remaining = budget.getBudgetAmount().subtract(spentAmount);
        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            remaining = BigDecimal.ZERO;
        }

        BudgetResponseDTO response = new BudgetResponseDTO();
        response.setBudgetAmount(budget.getBudgetAmount());
        response.setBudgetType(budget.getBudgetType());
        response.setSpentAmount(spentAmount);
        response.setRemainingBudget(remaining);

        return response;
    }

    /**
     * Calculate total spent amount for a user in a given date range.
     * @throws GroceryException 
     */
    private BigDecimal calculateSpentAmount(User user,BudgetType budgetType) throws GroceryException {
//    		LocalDate date=LocalDate.of(0, 0, 0);
//    		LocalTime time=LocalTime.of(0, 0);
    	    LocalDateTime startDate = LocalDateTime.of(1, 1, 1, 1, 1,1);
    	   LocalDateTime endDate=LocalDateTime.of(1, 1, 1, 1, 1,1);

    	   LocalDateTime today = LocalDateTime.now();
    	   
    	   Boolean isLeap = false;

       	if (budgetType.equals(BudgetType.WEEKLY)) {
       		
               if (today.getDayOfMonth() <= 7) {
                   startDate = today.withDayOfMonth(1);
                   endDate = today.withDayOfMonth(7);
               } else if (today.getDayOfMonth() <= 15) {
                   startDate = today.withDayOfMonth(8);
                   endDate = today.withDayOfMonth(15);
               } else if (today.getDayOfMonth() <= 22) {
                   startDate = today.withDayOfMonth(16);
                   endDate = today.withDayOfMonth(22);
               } else {
                   startDate = today.withDayOfMonth(23);
                 
               }
           } else if (budgetType == BudgetType.MONTHLY) {
        	   
        	   int year = today.getYear();
               
               if((year % 4== 0 && year % 100 != 0) ||  year % 400 == 0) {
            	 
                      isLeap = true;
            	   
               }
            
               startDate = today.withDayOfMonth(1);
               endDate = today.withDayOfMonth(today.getMonth().length(isLeap));
           } else {
               throw new GroceryException("Unsupported budget type: " + budgetType);
           }
    	   
    	   BigDecimal total = purchaseListRepository
    	           .getTotalSpentByUserAndDateRange(user, startDate, endDate);

    	   return total != null ? total : BigDecimal.ZERO;
    	}
    
    public BigDecimal getRemainingBudget(User user,BudgetType budgetType, LocalDate startDate) throws GroceryException {
    	   Budget budget = budgetRepository.findByUser(user)
    	           .orElseThrow(() -> new GroceryException("SERVICE.BUDGET_NOT_FOUND",HttpStatus.NOT_FOUND));

    	   BigDecimal spentAmount = getSpentAmountForCurrentPeriod(user, budgetType);

    	   return budget.getBudgetAmount()
    	           .subtract(spentAmount)
    	           .max(BigDecimal.ZERO);
    	}




    
    	
    }

