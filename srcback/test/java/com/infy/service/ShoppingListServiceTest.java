package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

import com.infy.factory.TestDataFactory;
import com.infy.grocerysync.dto.RecurringListDTO;
import com.infy.grocerysync.dto.ShoppingListDTO;
import com.infy.grocerysync.dto.ShoppingListItemDTO;
import com.infy.grocerysync.dto.ShoppingListItemLogDTO;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.Promotion;
import com.infy.grocerysync.entity.RecurringListHistory;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.entity.ShoppingListItem;
import com.infy.grocerysync.entity.ShoppingListItemLog;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.entity.TemplateShoppingList;
import com.infy.grocerysync.entity.TemplateShoppingListItem;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.PromotionType;
import com.infy.grocerysync.model.RecurringType;
import com.infy.grocerysync.model.ShoppingListLogType;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.repository.NotificationRepository;
import com.infy.grocerysync.repository.ProductRepository;
import com.infy.grocerysync.repository.RecurringListHistoryRepository;
import com.infy.grocerysync.repository.ShoppingListItemLogRepository;
import com.infy.grocerysync.repository.ShoppingListItemRepository;
import com.infy.grocerysync.repository.ShoppingListRepository;
import com.infy.grocerysync.repository.TemplateShoppingListItemRepository;
import com.infy.grocerysync.repository.TemplateShoppingListRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.service.NotificationService;
import com.infy.grocerysync.service.ShoppingListPermissionService;
import com.infy.grocerysync.service.ShoppingListServiceImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("Shopping List Service Tests")
class ShoppingListServiceTest {

   @Mock
   private ShoppingListRepository listRepo;
   @Mock
   private ShoppingListItemRepository itemRepo;
   @Mock
   private UserRepository userRepo;
   @Mock
   private ProductRepository prodRepo;
   @Mock
   private InventoryItemRepository inventoryItemRepository;
   @Mock
   private NotificationRepository notificationRepository;
   @Mock
   private ShoppingListItemLogRepository shoppingListItemLogRepository;
   @Mock
   private TemplateShoppingListRepository templateShoppingListRepository;
   @Mock
   private TemplateShoppingListItemRepository templateShoppingListItemRepository;
   @Mock
   private NotificationService notificationService;
   @Mock
   private ShoppingListPermissionService shoppingListPermissionService;
   @Mock
   private RecurringListHistoryRepository historyRepository;

   @InjectMocks
   private ShoppingListServiceImpl shoppingListService;

   private User sampleUser;
   private ShoppingList shoppingList;
   private Product sampleProduct;
   private Store sampleStore;
   private ShoppingListItem shoppingListItem;

   private static final Integer USER_ID = 1001;
   private static final Integer LIST_ID = 5001;
   private static final Integer PROD_ID = 3001;
   private static final Integer ITEM_ID = 7001;

   @BeforeEach
   void setUp() {
       sampleUser = TestDataFactory.createUser(USER_ID, "Yogeshwar", "yogeshwar@gs.com", 1);
       sampleUser.setId(USER_ID);
       
       shoppingList = new ShoppingList();
       shoppingList.setId(LIST_ID);
       shoppingList.setName("Monthly Groceries");
       shoppingList.setUser(sampleUser);
       shoppingList.setCreatedAt(LocalDateTime.now());
       shoppingList.setIsRecurring(false);
       sampleProduct = TestDataFactory.InventoryService.createProduct(PROD_ID, "Tomato");
       sampleProduct.setTags(new ArrayList<>());
       
       sampleStore = TestDataFactory.InventoryService.createStore(4000, "Target", null);

       shoppingListItem = new ShoppingListItem();
       shoppingListItem.setId(ITEM_ID);
       shoppingListItem.setShoppingList(shoppingList);
       shoppingListItem.setProduct(sampleProduct);
       shoppingListItem.setQuantity(2);
       shoppingListItem.setNotificationThreshold(10.0);

       shoppingList.setShoppingListItems(List.of(shoppingListItem));
   }

   @Nested
   @DisplayName("Get All Lists For a User")
   class GetUserListsTest {
       @Test
       @DisplayName("Success: Returns lists with items and products correctly")
       void getUserLists_Valid() throws GroceryException {
           when(userRepo.existsById(USER_ID)).thenReturn(true);
           when(listRepo.findByUserId(USER_ID)).thenReturn(List.of(shoppingList));

           List<ShoppingListDTO> result = shoppingListService.getUserLists(USER_ID);

           assertNotNull(result);
           assertEquals(1, result.size());
           assertEquals("Monthly Groceries", result.get(0).getName());
           assertEquals(1, result.get(0).getShoppingListItems().size());
           assertEquals(PROD_ID, result.get(0).getShoppingListItems().get(0).getProduct().getId());
       }

       @Test
       @DisplayName("Error: Fails when the user account does not exist")
       void getUserLists_UserNotFound() {
           when(userRepo.existsById(USER_ID)).thenReturn(false);

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.getUserLists(USER_ID));
           assertEquals("User not found", ex.getMessage());
       }

       @Test
       @DisplayName("Success: Works perfectly fine even if a list has items with no product data linked")
       void getUserLists_ItemWithNullProduct() throws GroceryException {
           shoppingListItem.setProduct(null);
           when(userRepo.existsById(USER_ID)).thenReturn(true);
           when(listRepo.findByUserId(USER_ID)).thenReturn(List.of(shoppingList));

           List<ShoppingListDTO> result = shoppingListService.getUserLists(USER_ID);

           assertNotNull(result);
           assertNull(result.get(0).getShoppingListItems().get(0).getProduct());
       }
   }

   @Nested
   @DisplayName("Get a Single List by ID")
   class GetShoppingListByIdTest {
       @Test
       @DisplayName("Success: Finds and returns the requested shopping list")
       void getShoppingListById_Valid() throws GroceryException {
           when(listRepo.existsById(LIST_ID)).thenReturn(true);
           when(listRepo.findById(LIST_ID)).thenReturn(Optional.of(shoppingList));

           ShoppingListDTO result = shoppingListService.getShoppingListById(LIST_ID);

           assertNotNull(result);
           assertEquals(LIST_ID, result.getId());
       }

       @Test
       @DisplayName("Error: Fails when the shopping list ID does not exist")
       void getShoppingListById_NotFound() {
           when(listRepo.existsById(LIST_ID)).thenReturn(false);

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.getShoppingListById(LIST_ID));
           assertEquals("Shopping list not found with id:" + LIST_ID, ex.getMessage());
       }
   }

   @Nested
   @DisplayName("Create List From a Template")
   class UseTemplateTest {
       @Test
       @DisplayName("Success: Copies items from a template into a new shopping list")
       void useTemplate_Valid() throws GroceryException {
           TemplateShoppingList template = new TemplateShoppingList();
           template.setId(9001);
           template.setName("Weekly Essentials");

           TemplateShoppingListItem tItem = new TemplateShoppingListItem();
           tItem.setProduct(sampleProduct);
           tItem.setQuantity(4);

           when(templateShoppingListRepository.findById(9001)).thenReturn(Optional.of(template));
           when(userRepo.findById(USER_ID)).thenReturn(Optional.of(sampleUser));
           when(listRepo.save(any(ShoppingList.class))).thenReturn(shoppingList);
           when(templateShoppingListItemRepository.findByTemplateShoppingListId(9001)).thenReturn(List.of(tItem));

           ShoppingList result = shoppingListService.useTemplate(9001, "My New List", USER_ID);

           assertNotNull(result);
           verify(itemRepo).saveAll(any(List.class));
       }

       @Test
       @DisplayName("Error: Fails when the template cannot be found")
       void useTemplate_TemplateNotFound() {
           when(templateShoppingListRepository.findById(9001)).thenReturn(Optional.empty());

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.useTemplate(9001, "My New List", USER_ID));
           assertEquals("Template not found", ex.getMessage());
       }

       @Test
       @DisplayName("Error: Fails when template is found but the customer profile does not exist")
       void useTemplate_UserNotFound() {
           TemplateShoppingList template = new TemplateShoppingList();
           template.setId(9001);

           when(templateShoppingListRepository.findById(9001)).thenReturn(Optional.of(template));
           when(userRepo.findById(USER_ID)).thenReturn(Optional.empty());

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.useTemplate(9001, "My New List", USER_ID));
           assertEquals("User not found", ex.getMessage());
       }
   }

   @Nested
   @DisplayName("Update Item Quantity")
   class UpdateQuantityTest {
       @Test
       @DisplayName("Success: Updates the item count and creates a change log entry")
       void updateQuantity_Valid_PositiveValue() throws GroceryException {
           when(itemRepo.findById(ITEM_ID)).thenReturn(Optional.of(shoppingListItem));
           when(itemRepo.save(any(ShoppingListItem.class))).thenReturn(shoppingListItem);
           when(userRepo.findById(USER_ID)).thenReturn(Optional.of(sampleUser));

           ShoppingListItemDTO result = shoppingListService.updateQuantity(ITEM_ID, 5, USER_ID);

           assertNotNull(result);
           assertEquals(5, result.getQuantity());
           verify(shoppingListItemLogRepository, times(1)).save(any(ShoppingListItemLog.class));
       }

       @Test
       @DisplayName("Success: Deletes the item completely when requested quantity is 0 or less")
       void updateQuantity_Valid_ZeroOrNegativeDeletes() throws GroceryException {
           when(itemRepo.findById(ITEM_ID)).thenReturn(Optional.of(shoppingListItem));

           ShoppingListItemDTO result = shoppingListService.updateQuantity(ITEM_ID, 0, USER_ID);

           assertNull(result);
           verify(itemRepo).delete(shoppingListItem);
       }

       @Test
       @DisplayName("Error: Fails if product does not exist in the shopping list records")
       void updateQuantity_ItemNotFound() {
           when(itemRepo.findById(ITEM_ID)).thenReturn(Optional.empty());

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.updateQuantity(ITEM_ID, 5, USER_ID));
           assertEquals("Product not found in shopping list", ex.getMessage());
       }
   }

   @Nested
   @DisplayName("Remove an Item From List")
   class RemoveItemTest {
       @Test
       @DisplayName("Success: Permanently deletes the item and clears its log history")
       void removeItem_Valid() throws GroceryException {
           when(itemRepo.findById(ITEM_ID)).thenReturn(Optional.of(shoppingListItem));

           shoppingListService.removeItem(ITEM_ID, USER_ID);

           verify(shoppingListItemLogRepository).deleteByShoppingListItemId(ITEM_ID);
           verify(itemRepo).delete(shoppingListItem);
       }

       @Test
       @DisplayName("Error: Fails when trying to remove an item that does not exist")
       void removeItem_NotFound() {
           when(itemRepo.findById(ITEM_ID)).thenReturn(Optional.empty());

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.removeItem(ITEM_ID, USER_ID));
           assertEquals("SERVICE.SHOPPINGLIST.ITEM_NOT_FOUND", ex.getMessage());
       }
   }

   @Nested
   @DisplayName("Create a New Empty List")
   class CreateListTest {
       @Test
       @DisplayName("Success: Saves a new empty shopping list for the user")
       void createList_Valid() throws GroceryException {
           ShoppingListDTO request = new ShoppingListDTO();
           request.setName("Diet Plan");
           
           when(userRepo.findById(USER_ID)).thenReturn(Optional.of(sampleUser));
           when(listRepo.save(any(ShoppingList.class))).thenReturn(shoppingList);

           ShoppingListDTO result = shoppingListService.createList(request, USER_ID);

           assertNotNull(result);
           verify(listRepo).save(any(ShoppingList.class));
       }

       @Test
       @DisplayName("Error: Fails to save list when user profile cannot be resolved")
       void createList_UserNotFound() {
           ShoppingListDTO request = new ShoppingListDTO();
           when(userRepo.findById(USER_ID)).thenReturn(Optional.empty());

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.createList(request, USER_ID));
           assertEquals("User not found", ex.getMessage());
       }
   }

   @Nested
   @DisplayName("Delete a Whole List")
   class DeleteListTest {
       @Test
       @DisplayName("Success: Deletes all items inside a list first, then deletes the list container")
       void deleteList_Valid() throws GroceryException {
           when(listRepo.findById(LIST_ID)).thenReturn(Optional.of(shoppingList));

           shoppingListService.deleteList(LIST_ID);

           verify(itemRepo).deleteByShoppingListId(LIST_ID);
           verify(listRepo).deleteById(LIST_ID);
       }

       @Test
       @DisplayName("Error: Fails when trying to purge a list that does not exist")
       void deleteList_NotFound() {
           when(listRepo.findById(LIST_ID)).thenReturn(Optional.empty());

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.deleteList(LIST_ID));
           assertEquals("Shopping list not found", ex.getMessage());
       }
   }

   @Nested
   @DisplayName("Add an Item to a List")
   class AddItemToListTest {
       @Test
       @DisplayName("Success: Increases the item quantity if the product is already in the list")
       void addItemToList_Exists_IncrementsQuantity() throws GroceryException {
           when(listRepo.findById(LIST_ID)).thenReturn(Optional.of(shoppingList));
           when(prodRepo.findById(PROD_ID)).thenReturn(Optional.of(sampleProduct));
           when(itemRepo.findByShoppingListIdAndProductId(LIST_ID, PROD_ID)).thenReturn(Optional.of(shoppingListItem));
           when(itemRepo.save(any(ShoppingListItem.class))).thenReturn(shoppingListItem);
           when(userRepo.findById(USER_ID)).thenReturn(Optional.of(sampleUser));

           ShoppingListItemDTO result = shoppingListService.addItemToList(LIST_ID, PROD_ID, USER_ID);

           assertNotNull(result);
           assertEquals(3, shoppingListItem.getQuantity());
       }

       @Test
       @DisplayName("Success: Adds a fresh new item card when the product is not in the list yet")
       void addItemToList_DoesNotExist_CreatesNewItem() throws GroceryException {
           when(listRepo.findById(LIST_ID)).thenReturn(Optional.of(shoppingList));
           when(prodRepo.findById(PROD_ID)).thenReturn(Optional.of(sampleProduct));
           when(itemRepo.findByShoppingListIdAndProductId(LIST_ID, PROD_ID)).thenReturn(Optional.empty());
           when(itemRepo.save(any(ShoppingListItem.class))).thenAnswer(invocation -> invocation.getArgument(0));
           when(userRepo.findById(USER_ID)).thenReturn(Optional.of(sampleUser));

           ShoppingListItemDTO result = shoppingListService.addItemToList(LIST_ID, PROD_ID, USER_ID);

           assertNotNull(result);
           assertEquals(1, result.getQuantity());
       }

       @Test
       @DisplayName("Error: Fails when adding an item to a missing list container key")
       void addItemToList_ListNotFound() {
           when(listRepo.findById(LIST_ID)).thenReturn(Optional.empty());

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.addItemToList(LIST_ID, PROD_ID, USER_ID));
           assertTrue(ex.getMessage().contains("Shopping list not found for user with id:"));
       }

       @Test
       @DisplayName("Error: Fails when the product cannot be found in product records")
       void addItemToList_ProductNotFound() {
           when(listRepo.findById(LIST_ID)).thenReturn(Optional.of(shoppingList));
           when(prodRepo.findById(PROD_ID)).thenReturn(Optional.empty());

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.addItemToList(LIST_ID, PROD_ID, USER_ID));
           assertTrue(ex.getMessage().contains("Product not found with id:"));
       }
   }

   @Nested
   @DisplayName("Set Alert Threshold for Price Drops")
   class SetNotificationThresholdTest {
       @Test
       @DisplayName("Success: Sends an alert card if the store's sale discount meets user preferences")
       void setNotificationThreshold_CreatesNotification() throws GroceryException {
           when(itemRepo.findById(ITEM_ID)).thenReturn(Optional.of(shoppingListItem));
           
           InventoryItem item = new InventoryItem();
           item.setId(444);
           item.setProduct(sampleProduct);
           item.setStore(sampleStore);
           
           Promotion promo = new Promotion();
           promo.setPercentage(25.0);
           promo.setType(PromotionType.FLAT_DISCOUNT);
           promo.setEndDate(LocalDateTime.of(2026, 12, 31, 23, 59));
           item.setPromotion(promo);

           when(inventoryItemRepository.findByProductId(PROD_ID)).thenReturn(List.of(item));

           shoppingListService.setNotificationThreshold(ITEM_ID, 10.0);

           verify(notificationRepository, times(1)).save(any(Notification.class));
       }

       @Test
       @DisplayName("Success: Removes active alerts if store discounts fall below user expectations")
       void setNotificationThreshold_DeletesNotifications() throws GroceryException {
           when(itemRepo.findById(ITEM_ID)).thenReturn(Optional.of(shoppingListItem));
           
           InventoryItem item = new InventoryItem();
           item.setId(444);
           item.setProduct(sampleProduct);
           item.setStore(sampleStore);
           
           Promotion promo = new Promotion();
           promo.setPercentage(5.0);
           promo.setType(PromotionType.FLAT_DISCOUNT);
           promo.setEndDate(LocalDateTime.of(2026, 12, 31, 23, 59));
           item.setPromotion(promo);

           when(inventoryItemRepository.findByProductId(PROD_ID)).thenReturn(List.of(item));

           shoppingListService.setNotificationThreshold(ITEM_ID, 10.0);

           verify(notificationRepository).deleteAllByInventoryItemId(444);
       }

       @Test
       @DisplayName("Success: Skips logic loop seamlessly if inventory item has no active active promotions running")
       void setNotificationThreshold_PromotionNull() throws GroceryException {
           when(itemRepo.findById(ITEM_ID)).thenReturn(Optional.of(shoppingListItem));
           
           InventoryItem item = new InventoryItem();
           item.setId(444);
           item.setPromotion(null); // No sale running right now

           when(inventoryItemRepository.findByProductId(PROD_ID)).thenReturn(List.of(item));

           shoppingListService.setNotificationThreshold(ITEM_ID, 10.0);

           verifyNoInteractions(notificationRepository);
       }

       @Test
       @DisplayName("Error: Fails when trying to update threshold details for a completely missing list row")
       void setNotificationThreshold_ItemNotFound() {
           when(itemRepo.findById(ITEM_ID)).thenReturn(Optional.empty());

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.setNotificationThreshold(ITEM_ID, 10.0));
           assertEquals("SERVICE.SHOPPING_LIST_ITEM.NOT_FOUND", ex.getMessage());
       }
   }

   @Nested
   @DisplayName("View Shopping Activity Logs")
   class GetShoppingListLogsTest {
       @Test
       @DisplayName("Success: Lets the list creator browse history tracking panels for their list")
       void getShoppingListLogs_Valid() throws GroceryException {
           User owner = new User();
           owner.setId(USER_ID);
           shoppingList.setUser(owner);

           when(listRepo.findById(LIST_ID)).thenReturn(Optional.of(shoppingList));
           
           ShoppingListItemLog logItem = new ShoppingListItemLog();
           logItem.setUser(sampleUser);
           logItem.setShoppingListItem(shoppingListItem);
           logItem.setAction(ShoppingListLogType.ADD);

           when(shoppingListItemLogRepository.findByShoppingListItem_ShoppingList_IdOrderByCreatedAtDescId(LIST_ID))
               .thenReturn(List.of(logItem));

           List<ShoppingListItemLogDTO> result = shoppingListService.getShoppingListLogs(LIST_ID, USER_ID);

           assertNotNull(result);
           assertEquals(1, result.size());
       }

       @Test
       @DisplayName("Error: Refuses access if an unverified user tries to sneak a peek at logs")
       void getShoppingListLogs_Unauthorized() {
           User owner = new User();
           owner.setId(USER_ID);
           shoppingList.setUser(owner);

           when(listRepo.findById(LIST_ID)).thenReturn(Optional.of(shoppingList));

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.getShoppingListLogs(LIST_ID, 9999));
           assertEquals("Only owner can view logs", ex.getMessage());
       }

       @Test
       @DisplayName("Error: Fails when attempting to view logs on a non-existent list ID metric")
       void getShoppingListLogs_ListNotFound() {
           when(listRepo.findById(LIST_ID)).thenReturn(Optional.empty());

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.getShoppingListLogs(LIST_ID, USER_ID));
           assertEquals("Shopping list not found", ex.getMessage());
       }
   }

   @Nested
   @DisplayName("Set List as Auto-Recurring")
   class MarkAsRecurringTest {
       @Test
       @DisplayName("Success: Activates cyclic scheduling and archives old recurrence patterns")
       void markAsRecurring_Valid() throws GroceryException {
           User owner = new User();
           owner.setId(USER_ID);
           shoppingList.setUser(owner);

           shoppingList.setRecurringType(RecurringType.WEEKLY);
           shoppingList.setRecurringFrequency(2);
           shoppingList.setIsRecurring(true);

           RecurringListDTO dto = new RecurringListDTO();
           dto.setRecurringType(RecurringType.WEEKLY);
           dto.setRecurringFrequency(4);

           when(listRepo.findById(LIST_ID)).thenReturn(Optional.of(shoppingList));

           ShoppingListDTO result = shoppingListService.markAsRecurring(LIST_ID, dto, USER_ID);

           assertNotNull(result);
           verify(historyRepository, times(1)).save(any(RecurringListHistory.class));
           verify(notificationService).createRecurringNotifications(shoppingList);
       }

       @Test
       @DisplayName("Success: Works perfectly fine even when copying old state variables that evaluate null")
       void markAsRecurring_OldValuesNull() throws GroceryException {
           User owner = new User();
           owner.setId(USER_ID);
           shoppingList.setUser(owner);

           shoppingList.setRecurringType(null); // No prior recurrence history
           shoppingList.setRecurringFrequency(null);
           shoppingList.setIsRecurring(null);

           RecurringListDTO dto = new RecurringListDTO();
           dto.setRecurringType(RecurringType.MONTHLY);
           dto.setRecurringFrequency(1);

           when(listRepo.findById(LIST_ID)).thenReturn(Optional.of(shoppingList));

           ShoppingListDTO result = shoppingListService.markAsRecurring(LIST_ID, dto, USER_ID);

           assertNotNull(result);
           verify(historyRepository).save(any(RecurringListHistory.class));
       }

       @Test
       @DisplayName("Error: Blocks changes if another user tries to change someone else's list settings")
       void markAsRecurring_UnauthorizedUser() {
           User owner = new User();
           owner.setId(USER_ID);
           shoppingList.setUser(owner);

           RecurringListDTO dto = new RecurringListDTO();
           when(listRepo.findById(LIST_ID)).thenReturn(Optional.of(shoppingList));

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.markAsRecurring(LIST_ID, dto, 9999));
           assertEquals("Unauthorized access", ex.getMessage());
       }

       @Test
       @DisplayName("Error: Fails when trying to adjust recurrence on a completely missing shopping list")
       void markAsRecurring_ListNotFound() {
           RecurringListDTO dto = new RecurringListDTO();
           when(listRepo.findById(LIST_ID)).thenReturn(Optional.empty());

           GroceryException ex = assertThrows(GroceryException.class, () -> shoppingListService.markAsRecurring(LIST_ID, dto, USER_ID));
           assertEquals("Shopping list not found", ex.getMessage());
       }
   }
}