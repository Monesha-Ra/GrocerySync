package com.infy.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.infy.grocerysync.dto.ShoppingListSharingDTO;
import com.infy.grocerysync.dto.request.ShoppingListSharingRequestDTO;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.entity.ShoppingListSharing;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.PermissionType;
import com.infy.grocerysync.repository.ShoppingListRepository;
import com.infy.grocerysync.repository.ShoppingListSharingRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.service.ShoppingListSharingServiceImpl;




@ExtendWith(MockitoExtension.class)
class ShoppingListSharingServiceImplTest {
    
	
	@InjectMocks
    private ShoppingListSharingServiceImpl service;
    
	
	@Mock
    private ShoppingListRepository shoppingListRepo;
    
	@Mock
    private ShoppingListSharingRepository shoppingListSharingRepo;
    
	@Mock
    private UserRepository userRepo;
    
	
	
	@Test
    void shareList_success() throws Exception {
    
		User owner = new User();
        owner.setId(1);
        User shared = new User();
        shared.setId(2);
        ShoppingList list = new ShoppingList();
        list.setUser(owner);
        
        
        ShoppingListSharingRequestDTO dto =
                new ShoppingListSharingRequestDTO();
        dto.setShoppingListId(1);
        dto.setEmail("aron@gs.com");
        dto.setPermission(PermissionType.UPDATE);
        when(shoppingListRepo.findById(1))
                .thenReturn(Optional.of(list));
        when(userRepo.findByEmail("aron@gs.com"))
                .thenReturn(Optional.of(shared));
        when(shoppingListSharingRepo
                .findByShoppingList_IdAndUser_Id(1,2))
                .thenReturn(Optional.empty());
        ShoppingListSharingDTO result =
                service.shareList(dto);
        assertNotNull(result);
    }
    
	
	@Test
    void shareList_alreadyShared() {
    
		
		User owner = new User();
        owner.setId(1);
        User shared = new User();
        shared.setId(2);
        
        
        ShoppingList list = new ShoppingList();
        list.setUser(owner);
        
        
        ShoppingListSharingRequestDTO dto =
                new ShoppingListSharingRequestDTO();
        dto.setShoppingListId(1);
        dto.setEmail("aron@gs.com");
        dto.setPermission(PermissionType.UPDATE);
        when(shoppingListRepo.findById(1))
                .thenReturn(Optional.of(list));
        when(userRepo.findByEmail("aron@gs.com"))
                .thenReturn(Optional.of(shared));
        when(shoppingListSharingRepo
                .findByShoppingList_IdAndUser_Id(1,2))
                .thenReturn(Optional.of(new ShoppingListSharing()));
        assertThrows(GroceryException.class,() -> service.shareList(dto));
    }
    
	
	@Test
    void getAllShares_success() throws Exception {
    
		
		
		User owner = new User();
        owner.setId(1);
        ShoppingList list = new ShoppingList();
        list.setUser(owner);
        when(shoppingListRepo.findById(1))
                .thenReturn(Optional.of(list));
        when(shoppingListSharingRepo.findByShoppingList_Id(1))
                .thenReturn(List.of(new ShoppingListSharing()));
        List<ShoppingListSharingDTO> result =
                service.getAllShares(1,1);
        assertEquals(1,result.size());
    }
    
	
	
	@Test
    void getAllShares_ownerOnly() {
    
		
		User owner = new User();
        owner.setId(1);
        ShoppingList list = new ShoppingList();
        list.setUser(owner);
        when(shoppingListRepo.findById(1))
                .thenReturn(Optional.of(list));
        assertThrows(GroceryException.class,
                () -> service.getAllShares(1,2));
    }
    
	
	@Test
    void updatePermission_success() throws Exception {
    
		
		User owner = new User();
        owner.setId(1);
        ShoppingList list = new ShoppingList();
        list.setUser(owner);
        ShoppingListSharing sharing =
                new ShoppingListSharing();
        sharing.setShoppingList(list);
        when(shoppingListSharingRepo.findById(1))
                .thenReturn(Optional.of(sharing));
        ShoppingListSharingDTO result =
                service.updatePermission(
                        1,
                        PermissionType.UPDATE,
                        1
                );
        assertNotNull(result);
    }
    
	
	@Test
    void updatePermission_noPermission() {
    
		
		User owner = new User();
        owner.setId(1);
        ShoppingList list = new ShoppingList();
        list.setUser(owner);
        ShoppingListSharing sharing =
                new ShoppingListSharing();
        sharing.setShoppingList(list);
        when(shoppingListSharingRepo.findById(1))
                .thenReturn(Optional.of(sharing));
        assertThrows(GroceryException.class,
                () -> service.updatePermission(
                        1,
                        PermissionType.UPDATE,
                        2
                ));
    }
	
	
	@Test
	void shareList_notSharableToSelf() {
		
		
		User owner=new User();
		owner.setId(1);
		ShoppingList list=new ShoppingList();
		list.setUser(owner);
		ShoppingListSharingRequestDTO request=new ShoppingListSharingRequestDTO();
		request.setShoppingListId(1);
		request.setPermission(PermissionType.UPDATE);
		request.setEmail("owner@gs.com");
		when(shoppingListRepo.findById(1)).thenReturn(Optional.of(list));
		when (userRepo.findByEmail("owner@gs.com"))
			.thenReturn(Optional.of(owner));
		assertThrows(GroceryException.class,()->service.shareList(request));
		
		
		}
	
	
	@Test 
	void getAllShares_notFound() {
		
		User owner=new User();
		owner.setId(1);
		ShoppingList list=new ShoppingList();
		list.setUser(owner);
		when(shoppingListRepo.findById(1)).thenReturn(Optional.of(list));
		when(shoppingListSharingRepo.findByShoppingList_Id(1))
			.thenReturn(List.of());
		
		assertThrows(GroceryException.class,()->service.getAllShares(1, 1));
		
		
		
	}
	@Test
	void getAllUserShares_success() throws GroceryException {
		ShoppingListSharing sharing=new ShoppingListSharing();
		when(shoppingListSharingRepo.findByUser_Id(1))
		.thenReturn(List.of(sharing));
		List<ShoppingListSharingDTO> result=service.getAllUserShares(1);
		assertEquals(1,result.size());
	}
	
	@Test
	void getAllUserShares_emptyList() throws GroceryException{
		when (shoppingListSharingRepo.findByUser_Id(1)).thenReturn(List.of());
		List<ShoppingListSharingDTO> result=service.getAllUserShares(1);
		assertTrue(result.isEmpty());
	}
	
	@Test 
	void updatePermission_shareIdNotFound() throws GroceryException{
		when(shoppingListSharingRepo.findById(1))
		.thenReturn(Optional.empty());
		assertThrows(GroceryException.class,()->service.updatePermission(1, PermissionType.UPDATE, 1));
	}
	@Test
	void shareList_userEmailNotFound() {
		ShoppingList list=new ShoppingList();
		ShoppingListSharingRequestDTO dto=new ShoppingListSharingRequestDTO();
		dto.setShoppingListId(1);
		dto.setEmail("abc@gs.com");
		when(shoppingListRepo.findById(1)).thenReturn(Optional.of(list));
		when(userRepo.findByEmail("abc@gs.com")).thenReturn(Optional.empty());
	
		assertThrows(GroceryException.class,()->service.shareList(dto));
	}
	
	
	@Test
	void shareList_listNotFound() {
		ShoppingListSharingRequestDTO dto=new ShoppingListSharingRequestDTO();
		dto.setShoppingListId(1);
		when(shoppingListRepo.findById(1)).thenReturn(Optional.empty());
		
		assertThrows(GroceryException.class,()->service.shareList(dto));

	}
}
