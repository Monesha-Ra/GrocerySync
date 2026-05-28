package com.infy.grocerysync.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.dto.RecurringListDTO;
import com.infy.grocerysync.dto.ShoppingListDTO;
import com.infy.grocerysync.dto.ShoppingListItemDTO;
import com.infy.grocerysync.dto.ShoppingListItemLogDTO;
import com.infy.grocerysync.dto.StoreDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.service.ShoppingListService;
import com.infy.grocerysync.service.StoreListService;

@RestController
@RequestMapping("/shoppinglists")
public class ShoppingListController {

	private static final String IS_USER = "hasRole('USER')";
	
	@Autowired
	private ShoppingListService shoppingListService ;

	@Autowired
	private StoreListService storelistserv;
	
	//Get all the lists
    @PreAuthorize(IS_USER)
    @GetMapping("")
    public ResponseEntity<List<ShoppingListDTO>> getUserLists(
    		@AuthenticationPrincipal GSUserDetails user) throws GroceryException {

        return ResponseEntity.ok(
                shoppingListService.getUserLists(user.getId())
        );

    }
   
    
    // Get one shopping list with all items
    @GetMapping("/{shoppinglistId}")
    @PreAuthorize(IS_USER)
    public ResponseEntity<ShoppingListDTO> getShoppingListById(
         
            @PathVariable Integer shoppinglistId) throws GroceryException {

        return ResponseEntity.ok(
                shoppingListService.getShoppingListById(shoppinglistId));
    }

 // Create a new shopping list
    @PostMapping("")
    @PreAuthorize(IS_USER)
    public ResponseEntity<ShoppingListDTO> createShoppingList(
            @AuthenticationPrincipal GSUserDetails user,
            @RequestBody ShoppingListDTO request) throws GroceryException {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shoppingListService.createList(
                        request,user.getId()
                ));
    }

 // Update item quantity (+1 or -1)
    @PutMapping("/items/{itemId}/quantity")
    @PreAuthorize(IS_USER)
    public ResponseEntity<ShoppingListItemDTO> updateQuantity(
            @PathVariable Integer itemId,
            @RequestParam int qty,@AuthenticationPrincipal GSUserDetails user) throws GroceryException {

        return ResponseEntity.ok(
                shoppingListService.updateQuantity(itemId, qty,user.getId())
        );
    }
    

    // Delete an entire shopping list
    @PreAuthorize(IS_USER)
    @DeleteMapping("/{shoppinglistId}")
    public ResponseEntity<String> deleteShoppingList(
            @PathVariable Integer shoppinglistId) throws GroceryException {

        shoppingListService.deleteList(shoppinglistId);
        return ResponseEntity.ok("Shopping list deleted successfully");
    }
    
    @PostMapping("/{shoppinglistId}/items/{productId}")
    @PreAuthorize(IS_USER)
    public ResponseEntity<ShoppingListItemDTO> addItemToList(
            @AuthenticationPrincipal GSUserDetails user,
            @PathVariable Integer shoppinglistId,
            @PathVariable Integer productId) throws GroceryException {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shoppingListService.addItemToList(
                        shoppinglistId,
                        productId,
                        user.getId()
                ));
    }

    @PutMapping("/{shoppinglistId}/recurring")
    @PreAuthorize(IS_USER)
    public ResponseEntity<String> markRecurring(
           @AuthenticationPrincipal GSUserDetails user,
           @PathVariable Integer shoppinglistId,
           @RequestBody RecurringListDTO dto
    ) throws GroceryException {

       shoppingListService.markAsRecurring(
               shoppinglistId,
               dto,
               user.getId()
       );

       return ResponseEntity.ok("Recurring settings updated successfully");
    }


    @PutMapping("/{listId}/recurring/remove")
    public ResponseEntity<String> removeRecurring(@PathVariable Integer listId) {

       shoppingListService.removeRecurring(listId);

       return ResponseEntity.ok("Recurring removed");
    }

    
    //remove items
    // Remove item from shopping list
    
    @DeleteMapping("/items/{itemId}")
    @PreAuthorize(IS_USER)
    public ResponseEntity<String> removeItem(
            @PathVariable Integer itemId,@AuthenticationPrincipal GSUserDetails user) throws GroceryException {

        shoppingListService.removeItem(itemId,user.getId());
        return ResponseEntity.ok("Item deleted successfully");
    }
    
    //get all stores
    @GetMapping("/stores")
    public ResponseEntity<List<StoreDTO>> getAllStores() throws GroceryException {

        return ResponseEntity.ok(
                storelistserv.getAllStores()
        );
    }
    
    @PatchMapping("/items/{itemId}/threshold")
    @PreAuthorize(IS_USER)
    public ResponseEntity<Void> setThresholdNotification(@PathVariable Integer itemId,@RequestParam Double threshold) throws GroceryException{
    	shoppingListService.setNotificationThreshold(itemId, threshold);
    	return null;
    }
    
    
    @GetMapping("/logs")
    @PreAuthorize(IS_USER)
    public ResponseEntity<List<ShoppingListItemLogDTO>> getShoppingListLogs(@RequestParam Integer shoppingListId,@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
    	shoppingListService.getShoppingListLogs(shoppingListId,user.getId());
    	return new ResponseEntity<List<ShoppingListItemLogDTO>>(shoppingListService.getShoppingListLogs(shoppingListId,user.getId()),HttpStatus.OK);
    }
    
	
}
