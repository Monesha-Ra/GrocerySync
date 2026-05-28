package com.infy.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.infy.grocerysync.entity.Favourite;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.FavouriteRepository;
import com.infy.grocerysync.repository.ProductRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.service.FavouriteServiceImpl;



@ExtendWith(MockitoExtension.class)
class FavouriteServiceImplTest {
    @InjectMocks
    private FavouriteServiceImpl favouriteService;
    
    @Mock
    private FavouriteRepository favRepo;
    
    @Mock
    private ProductRepository prodRepo;
    
    @Mock
    private UserRepository userRepo;
    
    @Test
    void toggleFavourite_addSuccess() throws Exception {
    	
    	
        Product product = new Product();
        User user = new User();
        when(favRepo.findByUserIdAndProductId(1,1))
                .thenReturn(Optional.empty());
        when(prodRepo.getById(1))
                .thenReturn(product);
        when(userRepo.findById(1))
                .thenReturn(Optional.of(user));
        boolean result = favouriteService.toggleFavourite(1,1);
        assertTrue(result);
    }
    
    
    @Test
    void toggleFavourite_removeSuccess() throws Exception {
    	
    	
    	
        Favourite favourite = new Favourite();
        when(favRepo.findByUserIdAndProductId(1,1))
                .thenReturn(Optional.of(favourite));
        boolean result = favouriteService.toggleFavourite(1,1);
        assertFalse(result);
        verify(favRepo).delete(favourite);
    }
    
    
    @Test
    void toggleFavourite_userNotFound() {
    	
    	
        Product product = new Product();
        when(favRepo.findByUserIdAndProductId(1,1))
                .thenReturn(Optional.empty());
        when(prodRepo.getById(1))
                .thenReturn(product);
        when(userRepo.findById(1))
                .thenReturn(Optional.empty());
        assertThrows(GroceryException.class,
                () -> favouriteService.toggleFavourite(1,1));
    }
    
    
    @Test
    void getAllFavourites_success() throws Exception {
    	
    	
        Product product = new Product();
        product.setId(10);
        Favourite favourite = new Favourite();
        favourite.setProduct(product);
        when(favRepo.findByUserId(1))
                .thenReturn(List.of(favourite));
        List<Integer> result =
                favouriteService.getAllFavouritesByUserId(1);
        assertEquals(1,result.size());
    }
    
    
    @Test
    void getAllFavourites_empty() {
    	
    	
        when(favRepo.findByUserId(1))
                .thenReturn(List.of());
        assertThrows(GroceryException.class,
                () -> favouriteService.getAllFavouritesByUserId(1));
    }
}
