package com.infy.service;



import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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

import com.infy.grocerysync.dto.ProductDTO;
import com.infy.grocerysync.dto.ShoppingListDTO;
import com.infy.grocerysync.dto.TemplateShoppingListDTO;
import com.infy.grocerysync.dto.TemplateShoppingListItemDTO;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.entity.ShoppingListItem;
import com.infy.grocerysync.entity.TemplateShoppingList;
import com.infy.grocerysync.entity.TemplateShoppingListItem;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.ProductRepository;
import com.infy.grocerysync.repository.ShoppingListItemRepository;
import com.infy.grocerysync.repository.ShoppingListRepository;
import com.infy.grocerysync.repository.TemplateShoppingListItemRepository;
import com.infy.grocerysync.repository.TemplateShoppingListRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.service.TemplateShoppingListServiceImpl;

@ExtendWith(MockitoExtension.class)
class TemplateShoppingListServiceTest {

   @InjectMocks
   private TemplateShoppingListServiceImpl service;

   @Mock
   private TemplateShoppingListRepository templateRepo;

   @Mock
   private TemplateShoppingListItemRepository templateItemRepo;

   @Mock
   private ProductRepository productRepo;

   @Mock
   private UserRepository userRepo;

   @Mock
   private ShoppingListRepository shoppingListRepo;

   @Mock
   private ShoppingListItemRepository shoppingListItemRepo;

   private User user;
   private Product product;
   private TemplateShoppingList template;
   private TemplateShoppingListItem templateItem;

   @BeforeEach
   void setUp() {

       user = new User();
       user.setId(1);
       user.setName("Aron");

       product = new Product();
       product.setId(100);
       product.setName("Tomato");

       template = new TemplateShoppingList();
       template.setId(10);
       template.setName("Weekly Template");
       template.setTag("Groceries");
       template.setUser(user);
       template.setCreatedAt(LocalDateTime.now());

       templateItem = new TemplateShoppingListItem();
       templateItem.setId(1000);
       templateItem.setProduct(product);
       templateItem.setQuantity(2);
       templateItem.setNotificationThreshold(10.0);
       templateItem.setTemplateShoppingList(template);

       template.setTemplateShoppingListItems(List.of(templateItem));
   }

   @Nested
   @DisplayName("getUserTemplates")
   class GetUserTemplatesTest {

       @Test
       void getUserTemplates_success() throws GroceryException {

           when(userRepo.existsById(1)).thenReturn(true);
           when(templateRepo.findByUserId(1))
                   .thenReturn(List.of(template));

           List<TemplateShoppingListDTO> result =
                   service.getUserTemplates(1);

           assertNotNull(result);
           assertEquals(1, result.size());
           assertEquals("Weekly Template",
                   result.get(0).getName());

           assertEquals(1,
                   result.get(0)
                   .getTemplateShoppingListItems()
                   .size());
       }

       @Test
       void getUserTemplates_emptyList() throws GroceryException {

           when(userRepo.existsById(1)).thenReturn(true);
           when(templateRepo.findByUserId(1))
                   .thenReturn(Collections.emptyList());

           List<TemplateShoppingListDTO> result =
                   service.getUserTemplates(1);

           assertTrue(result.isEmpty());
       }

       @Test
       void getUserTemplates_userNotFound() {

           when(userRepo.existsById(1)).thenReturn(false);

           GroceryException ex =
                   assertThrows(GroceryException.class,
                           () -> service.getUserTemplates(1));

           assertEquals("User not found",
                   ex.getMessage());
       }
   }

   @Nested
   @DisplayName("createTemplate")
   class CreateTemplateTest {

       @Test
       void createTemplate_success() throws GroceryException {

           TemplateShoppingListDTO request =
                   new TemplateShoppingListDTO();

           request.setName("Monthly");
           request.setTag("Vegetables");

           when(userRepo.findById(1))
                   .thenReturn(Optional.of(user));

           when(templateRepo.save(org.mockito.ArgumentMatchers.any(
                   TemplateShoppingList.class)))
                   .thenAnswer(invocation -> invocation.getArgument(0));

           TemplateShoppingListDTO result =
                   service.createTemplate(request, 1);

           assertNotNull(result);
           assertEquals("Monthly", result.getName());
           assertEquals("Vegetables", result.getTag());
       }

       @Test
       void createTemplate_userNotFound() {

           TemplateShoppingListDTO request =
                   new TemplateShoppingListDTO();

           when(userRepo.findById(1))
                   .thenReturn(Optional.empty());

           GroceryException ex =
                   assertThrows(GroceryException.class,
                           () -> service.createTemplate(request, 1));

           assertEquals("User not found",
                   ex.getMessage());
       }
   }

   @Nested
   @DisplayName("getTemplateById")
   class GetTemplateByIdTest {

       @Test
       void getTemplateById_success() throws GroceryException {

           when(templateRepo.findByIdAndUserId(10, 1))
                   .thenReturn(Optional.of(template));

           TemplateShoppingListDTO result =
                   service.getTemplateById(10, 1);

           assertNotNull(result);
           assertEquals("Weekly Template",
                   result.getName());
       }

       @Test
       void getTemplateById_notFound() {

           when(templateRepo.findByIdAndUserId(10, 1))
                   .thenReturn(Optional.empty());

           GroceryException ex =
                   assertThrows(GroceryException.class,
                           () -> service.getTemplateById(10, 1));

           assertEquals("Template not found",
                   ex.getMessage());
       }
   }

   @Nested
   @DisplayName("addItemToTemplate")
   class AddItemToTemplateTest {

       @Test
       void addItemToTemplate_newItem() throws GroceryException {

           when(templateRepo.findByIdAndUserId(10, 1))
                   .thenReturn(Optional.of(template));

           when(productRepo.findById(100))
                   .thenReturn(Optional.of(product));

           when(templateItemRepo
                   .findByTemplateShoppingListIdAndProductId(10, 100))
                   .thenReturn(Optional.empty());

           when(templateItemRepo.save(org.mockito.ArgumentMatchers.any(
                   TemplateShoppingListItem.class)))
                   .thenAnswer(invocation -> invocation.getArgument(0));

           TemplateShoppingListItemDTO result =
                   service.addItemToTemplate(10, 100, 1);

           assertNotNull(result);
           assertEquals(1, result.getQuantity());
       }

       @Test
       void addItemToTemplate_existingItem() throws GroceryException {

           when(templateRepo.findByIdAndUserId(10, 1))
                   .thenReturn(Optional.of(template));

           when(productRepo.findById(100))
                   .thenReturn(Optional.of(product));

           when(templateItemRepo
                   .findByTemplateShoppingListIdAndProductId(10, 100))
                   .thenReturn(Optional.of(templateItem));

           when(templateItemRepo.save(templateItem))
                   .thenReturn(templateItem);

           TemplateShoppingListItemDTO result =
                   service.addItemToTemplate(10, 100, 1);

           assertNotNull(result);
           assertEquals(3, templateItem.getQuantity());
       }

       @Test
       void addItemToTemplate_templateNotFound() {

           when(templateRepo.findByIdAndUserId(10, 1))
                   .thenReturn(Optional.empty());

           GroceryException ex =
                   assertThrows(GroceryException.class,
                           () -> service.addItemToTemplate(10, 100, 1));

           assertEquals("Template not found",
                   ex.getMessage());
       }

       @Test
       void addItemToTemplate_productNotFound() {

           when(templateRepo.findByIdAndUserId(10, 1))
                   .thenReturn(Optional.of(template));

           when(productRepo.findById(100))
                   .thenReturn(Optional.empty());

           GroceryException ex =
                   assertThrows(GroceryException.class,
                           () -> service.addItemToTemplate(10, 100, 1));

           assertEquals("Product not found",
                   ex.getMessage());
       }
   }

   @Nested
   @DisplayName("updateQuantity")
   class UpdateQuantityTest {

       @Test
       void updateQuantity_success() throws GroceryException {

           when(templateItemRepo.findById(1000))
                   .thenReturn(Optional.of(templateItem));

           when(templateItemRepo.save(templateItem))
                   .thenReturn(templateItem);

           TemplateShoppingListItemDTO result =
                   service.updateQuantity(1000, 5, 1);

           assertNotNull(result);
           assertEquals(5, templateItem.getQuantity());
       }

       @Test
       void updateQuantity_deleteWhenZero() throws GroceryException {

           when(templateItemRepo.findById(1000))
                   .thenReturn(Optional.of(templateItem));

           TemplateShoppingListItemDTO result =
                   service.updateQuantity(1000, 0, 1);

           assertNull(result);

           verify(templateItemRepo)
                   .delete(templateItem);
       }

       @Test
       void updateQuantity_accessDenied() {

           when(templateItemRepo.findById(1000))
                   .thenReturn(Optional.of(templateItem));

           GroceryException ex =
                   assertThrows(GroceryException.class,
                           () -> service.updateQuantity(1000, 5, 2));

           assertEquals("Access denied",
                   ex.getMessage());
       }

       @Test
       void updateQuantity_itemNotFound() {

           when(templateItemRepo.findById(1000))
                   .thenReturn(Optional.empty());

           GroceryException ex =
                   assertThrows(GroceryException.class,
                           () -> service.updateQuantity(1000, 5, 1));

           assertEquals("Template item not found",
                   ex.getMessage());
       }
   }

   @Nested
   @DisplayName("removeItem")
   class RemoveItemTest {

       @Test
       void removeItem_success() throws GroceryException {

           when(templateItemRepo.findById(1000))
                   .thenReturn(Optional.of(templateItem));

           service.removeItem(1000, 1);

           verify(templateItemRepo)
                   .delete(templateItem);
       }

       @Test
       void removeItem_accessDenied() {

           when(templateItemRepo.findById(1000))
                   .thenReturn(Optional.of(templateItem));

           GroceryException ex =
                   assertThrows(GroceryException.class,
                           () -> service.removeItem(1000, 2));

           assertEquals("Access denied",
                   ex.getMessage());
       }

       @Test
       void removeItem_notFound() {

           when(templateItemRepo.findById(1000))
                   .thenReturn(Optional.empty());

           GroceryException ex =
                   assertThrows(GroceryException.class,
                           () -> service.removeItem(1000, 1));

           assertEquals("Template item not found",
                   ex.getMessage());
       }
   }

   @Nested
   @DisplayName("deleteTemplate")
   class DeleteTemplateTest {

       @Test
       void deleteTemplate_success() throws GroceryException {

           when(templateRepo.findByIdAndUserId(10, 1))
                   .thenReturn(Optional.of(template));

           service.deleteTemplate(10, 1);

           verify(templateItemRepo)
                   .deleteByTemplateShoppingListId(10);

           verify(templateRepo)
                   .delete(template);
       }

       @Test
       void deleteTemplate_notFound() {

           when(templateRepo.findByIdAndUserId(10, 1))
                   .thenReturn(Optional.empty());

           GroceryException ex =
                   assertThrows(GroceryException.class,
                           () -> service.deleteTemplate(10, 1));

           assertEquals("Template not found",
                   ex.getMessage());
       }
   }

   @Nested
   @DisplayName("useTemplate")
   class UseTemplateTest {

       @Test
       void useTemplate_success() throws GroceryException {

           ShoppingList savedList = new ShoppingList();

           savedList.setId(500);
           savedList.setName("New Shopping List");
           savedList.setTag("Groceries");
           savedList.setCreatedAt(LocalDateTime.now());

           when(templateRepo.findByIdAndUserId(10, 1))
                   .thenReturn(Optional.of(template));

           when(userRepo.findById(1))
                   .thenReturn(Optional.of(user));

           when(shoppingListRepo.save(org.mockito.ArgumentMatchers.any(
                   ShoppingList.class)))
                   .thenReturn(savedList);

           ShoppingListDTO result =
                   service.useTemplate(
                           10,
                           "New Shopping List",
                           1);

           assertNotNull(result);
           assertEquals("New Shopping List",
                   result.getName());

           verify(shoppingListItemRepo)
                   .save(org.mockito.ArgumentMatchers.any(
                           ShoppingListItem.class));
       }

       @Test
       void useTemplate_templateNotFound() {

           when(templateRepo.findByIdAndUserId(10, 1))
                   .thenReturn(Optional.empty());

           GroceryException ex =
                   assertThrows(GroceryException.class,
                           () -> service.useTemplate(
                                   10,
                                   "List",
                                   1));

           assertEquals("Template not found",
                   ex.getMessage());
       }

       @Test
       void useTemplate_userNotFound() {

           when(templateRepo.findByIdAndUserId(10, 1))
                   .thenReturn(Optional.of(template));

           when(userRepo.findById(1))
                   .thenReturn(Optional.empty());

           GroceryException ex =
                   assertThrows(GroceryException.class,
                           () -> service.useTemplate(
                                   10,
                                   "List",
                                   1));

           assertEquals("User not found",
                   ex.getMessage());
       }

       @Test
       void useTemplate_emptyTemplateItems()
               throws GroceryException {

           template.setTemplateShoppingListItems(
                   new ArrayList<>());

           ShoppingList savedList = new ShoppingList();

           savedList.setId(200);

           when(templateRepo.findByIdAndUserId(10, 1))
                   .thenReturn(Optional.of(template));

           when(userRepo.findById(1))
                   .thenReturn(Optional.of(user));

           when(shoppingListRepo.save(org.mockito.ArgumentMatchers.any(
                   ShoppingList.class)))
                   .thenReturn(savedList);

           ShoppingListDTO result =
                   service.useTemplate(
                           10,
                           "Empty Template",
                           1);

           assertNotNull(result);

           verify(shoppingListItemRepo, never())
                   .save(org.mockito.ArgumentMatchers.any(
                           ShoppingListItem.class));
       }
       
       @Test
       void updateQuantity_negativeQuantity_deletesItem()
              throws GroceryException {

          when(templateItemRepo.findById(1000))
                  .thenReturn(Optional.of(templateItem));

          TemplateShoppingListItemDTO result =
                  service.updateQuantity(1000, -5, 1);

          assertNull(result);

          verify(templateItemRepo)
                  .delete(templateItem);
       }

       @Test
       void getUserTemplates_templateWithNoItems()
              throws GroceryException {

          template.setTemplateShoppingListItems(
                  Collections.emptyList());

          when(userRepo.existsById(1))
                  .thenReturn(true);

          when(templateRepo.findByUserId(1))
                  .thenReturn(List.of(template));

          List<TemplateShoppingListDTO> result =
                  service.getUserTemplates(1);

          assertEquals(1, result.size());

          assertTrue(
                  result.get(0)
                  .getTemplateShoppingListItems()
                  .isEmpty()
          );
       }

       @Test
       void createTemplate_verifyUserAssigned()
              throws GroceryException {

          TemplateShoppingListDTO request =
                  new TemplateShoppingListDTO();

          request.setName("Template");

          request.setTag("Tag");

          when(userRepo.findById(1))
                  .thenReturn(Optional.of(user));

          when(templateRepo.save(
                  org.mockito.ArgumentMatchers.any(
                          TemplateShoppingList.class)))
                  .thenAnswer(invocation -> invocation.getArgument(0));

          TemplateShoppingListDTO result =
                  service.createTemplate(request, 1);

          assertEquals("Template", result.getName());

          assertEquals("Tag", result.getTag());
       }

       @Test
       void addItemToTemplate_existingItemQuantityIncremented()
              throws GroceryException {

          templateItem.setQuantity(10);

          when(templateRepo.findByIdAndUserId(10, 1))
                  .thenReturn(Optional.of(template));

          when(productRepo.findById(100))
                  .thenReturn(Optional.of(product));

          when(templateItemRepo
                  .findByTemplateShoppingListIdAndProductId(
                          10,
                          100))
                  .thenReturn(Optional.of(templateItem));

          when(templateItemRepo.save(templateItem))
                  .thenReturn(templateItem);

          service.addItemToTemplate(10, 100, 1);

          assertEquals(11, templateItem.getQuantity());
       }

       
   }
}