package com.infy.service;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.entity.ShoppingListSharing;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.PermissionType;
import com.infy.grocerysync.repository.ShoppingListRepository;
import com.infy.grocerysync.repository.ShoppingListSharingRepository;
import com.infy.grocerysync.service.ShoppingListPermissionServiceImpl;



@ExtendWith(MockitoExtension.class)
class ShoppingListPermissionServiceImplTest {
    
	@InjectMocks
    private ShoppingListPermissionServiceImpl service;
    
	
	@Mock
    private ShoppingListRepository shoppingListRepo;
    
	@Mock
    private ShoppingListSharingRepository shoppingListSharingRepo;
    
	
	@Test
    void validatePermission_ownerSuccess()throws GroceryException {
        User owner = new User();
        owner.setId(1);
        ShoppingList list = new ShoppingList();
        list.setUser(owner);
        when(shoppingListRepo.findById(1))
                .thenReturn(Optional.of(list));
        assertDoesNotThrow(()->
                service.validatePermissionAccess(1,1));
    }
    
	
	@Test
    void validatePermission_updatePermissionSuccess() throws GroceryException {
		
        User owner = new User();
        owner.setId(1);
        ShoppingList list = new ShoppingList();
        list.setId(1);
        list.setUser(owner);
        ShoppingListSharing sharing = new ShoppingListSharing();
        sharing.setPermission(PermissionType.UPDATE);
        when(shoppingListRepo.findById(1))
                .thenReturn(Optional.of(list));
        when(shoppingListSharingRepo
                .findByShoppingList_IdAndUser_Id(1,2))
                .thenReturn(Optional.of(sharing));
        assertDoesNotThrow(()->service.validatePermissionAccess(1,2));
    }
    
	
	@Test
    void validatePermission_noShare() throws GroceryException{
		
        User owner = new User();
        owner.setId(1);
        ShoppingList list = new ShoppingList();
        list.setId(1);
        list.setUser(owner);
        when(shoppingListRepo.findById(1))
                .thenReturn(Optional.of(list));
        when(shoppingListSharingRepo
                .findByShoppingList_IdAndUser_Id(1,2))
                .thenReturn(Optional.empty());
        assertThrows(GroceryException.class,
                () -> service.validatePermissionAccess(1,2));
    
	
	}
    
	
	@Test
    void validatePermission_readOnly() throws GroceryException {
		
        User owner = new User();
        owner.setId(1);
        ShoppingList list = new ShoppingList();
        list.setId(1);
        list.setUser(owner);
        
        
        ShoppingListSharing sharing = new ShoppingListSharing();
        
        sharing.setPermission(PermissionType.READ);
        when(shoppingListRepo.findById(1))
                .thenReturn(Optional.of(list));
        when(shoppingListSharingRepo
                .findByShoppingList_IdAndUser_Id(1,2))
                .thenReturn(Optional.of(sharing));
        assertThrows(GroceryException.class,
                () -> service.validatePermissionAccess(1,2));
    }
}
