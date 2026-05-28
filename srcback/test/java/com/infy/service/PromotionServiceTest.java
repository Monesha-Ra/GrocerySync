package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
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
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.http.HttpStatus;

import com.infy.factory.TestDataFactory;
import com.infy.grocerysync.dto.PromotionDTO;
import com.infy.grocerysync.dto.StoreDTO;
import com.infy.grocerysync.dto.request.AnalyticsRequestDTO;
import com.infy.grocerysync.dto.request.DailyPromoUsage;
import com.infy.grocerysync.dto.request.PromotionUpdateRequestDTO;
import com.infy.grocerysync.dto.response.PromotionAnalyticsReportDTO;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.Promotion;
import com.infy.grocerysync.entity.PurchaseList;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.PromotionType;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.repository.NotificationRepository;
import com.infy.grocerysync.repository.PromotionRepository;
import com.infy.grocerysync.repository.PurchaseListItemRepository;
import com.infy.grocerysync.repository.StoreRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.service.PromotionService;
import com.infy.grocerysync.service.PromotionServiceImpl;

@ExtendWith(MockitoExtension.class)
class PromotionServiceTest {

	private static final Integer ADMIN_ID = 1000;

	@Mock
	private StoreRepository storeRepo;

	@Mock
	private PromotionRepository promotionRepo;

	@Mock
	private InventoryItemRepository inventoryRepo;

	@Mock
	private NotificationRepository notificationRepo;

	@Mock
	private UserRepository userRepo;
	
	@Mock
	private PurchaseListItemRepository purchaseListItemRepo;

	@InjectMocks
	private PromotionService promotionService = new PromotionServiceImpl();

	private List<Promotion> promotions;
	private List<Store> stores;
	private List<InventoryItem> inventoryItems;
	private List<User> users;
	private List<PurchaseList> purchaseLists;

	private ModelMapper mapper = new ModelMapper();

	private static final String PROMOTION_NOT_FOUND = "SERVICE.PROMOTION.PROMOTION_NOT_FOUND";

	@BeforeEach
	void setup() {
		User u1 = TestDataFactory.createUser(1000, "Target Admin", "admin@target.com", 0);
		User u2 = TestDataFactory.createUser(1001, "Walmart Admin", "admin@walmart.com", 0);
		User u3 =  TestDataFactory.createUser(1002, "Nizam", "nizam@gs.com",1);
		users = List.of(u1, u2);

		Store s1 = TestDataFactory.InventoryService.createStore(4000, "Target", u1);
		Store s2 = TestDataFactory.InventoryService.createStore(4001, "Walmart", u2);
		stores = List.of(s1, s2);

		Promotion pr1 = TestDataFactory.PromotionService.createPromotion(9000, "Promotion", s1,
				PromotionType.FLAT_DISCOUNT, 10.0);
		Promotion pr2 = TestDataFactory.PromotionService.createPromotion(9001, "Promotion 2", s1,
				PromotionType.FLAT_DISCOUNT, 10.0);
		promotions = List.of(pr1, pr2);

		Product p1 = TestDataFactory.InventoryService.createProduct(3000, "Tomato");
		Product p2 = TestDataFactory.InventoryService.createProduct(3001, "Potato");
		Product p3 = TestDataFactory.InventoryService.createProduct(3002, "Apple");

		InventoryItem i1 = TestDataFactory.InventoryService.createInventoryItem(7000, s1, p1, 50, 50, pr1);
		InventoryItem i2 = TestDataFactory.InventoryService.createInventoryItem(7001, s2, p2, 50, 50, pr2);
		InventoryItem i3 = TestDataFactory.InventoryService.createInventoryItem(7002, s1, p3, 50, 50, null);
		inventoryItems = List.of(i1, i2, i3);
		
		
		PurchaseList pl1 = TestDataFactory.PurchaseListService.createPurchaseList(u3, i1);
		purchaseLists = List.of(pl1);

	}

	@Nested
	@DisplayName("createPromotion")
	class CreatePromotionTest {
		@Test
		@DisplayName("Valid: Creates new promotion")
		void createPromotion_Valid() throws GroceryException {
			Promotion promotion = promotions.getFirst();
			Store store = stores.getFirst();

			PromotionDTO request = mapper.map(promotion, PromotionDTO.class);
			request.setStore(null);

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(store));
			when(promotionRepo.save(any())).thenReturn(promotion);

			PromotionDTO actual = promotionService.createPromotion(request, ADMIN_ID);

			request.setStore(mapper.map(store, StoreDTO.class));
			assertEquals(request, actual);
			assertNotNull(actual.getStore());

			verify(storeRepo).findByAdminId(ADMIN_ID);
			verify(promotionRepo).save(any());
		}
	}

	@Nested
	@DisplayName("getAllPromotions")
	class GetAllPromotionsTest {
		@Test
		@DisplayName("Valid: Returns all promotions")
		void getAllPromotions_Valid_All() throws GroceryException {
			when(promotionRepo.findByStoreAdminIdAndIsDeletedFalse(ADMIN_ID)).thenReturn(promotions);

			List<PromotionDTO> expected = mapper.map(promotions, new TypeToken<List<PromotionDTO>>() {
			}.getType());
			List<PromotionDTO> actual = promotionService.getAllPromotions(null, ADMIN_ID);

			assertEquals(expected, actual);

			verify(promotionRepo).findByStoreAdminIdAndIsDeletedFalse(ADMIN_ID);
			verify(promotionRepo, never()).getActivePromotionsByStoreAdminId(anyInt());
			verify(promotionRepo, never()).getExpiredPromotionsByStoreAdminId(anyInt());
		}

		@Test
		@DisplayName("Valid: Returns all active promotions")
		void getAllPromotions_Valid_Active() throws GroceryException {
			when(promotionRepo.getActivePromotionsByStoreAdminId(ADMIN_ID)).thenReturn(promotions);

			List<PromotionDTO> expected = mapper.map(promotions, new TypeToken<List<PromotionDTO>>() {
			}.getType());
			List<PromotionDTO> actual = promotionService.getAllPromotions(true, ADMIN_ID);

			assertEquals(expected, actual);

			verify(promotionRepo).getActivePromotionsByStoreAdminId(ADMIN_ID);
			verify(promotionRepo, never()).findByStoreAdminIdAndIsDeletedFalse(anyInt());
			verify(promotionRepo, never()).getExpiredPromotionsByStoreAdminId(anyInt());
		}

		@Test
		@DisplayName("Valid: Returns all expired promotions")
		void getAllPromotions_Valid_Expired() throws GroceryException {
			when(promotionRepo.getExpiredPromotionsByStoreAdminId(ADMIN_ID)).thenReturn(promotions);

			List<PromotionDTO> expected = mapper.map(promotions, new TypeToken<List<PromotionDTO>>() {
			}.getType());
			List<PromotionDTO> actual = promotionService.getAllPromotions(false, ADMIN_ID);

			assertEquals(expected, actual);

			verify(promotionRepo).getExpiredPromotionsByStoreAdminId(ADMIN_ID);
			verify(promotionRepo, never()).findByStoreAdminIdAndIsDeletedFalse(anyInt());
			verify(promotionRepo, never()).getActivePromotionsByStoreAdminId(anyInt());
		}
	}

	@Nested
	@DisplayName("deletePromotion")
	class DeletePromotionTest {
		private static final Integer PROMOTION_ID = 9000;

		@Test
		@DisplayName("Throws: Promotion not found")
		void deletePromotion_Invalid_PromotionNotFound() {
			when(promotionRepo.findById(PROMOTION_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> promotionService.deletePromotion(PROMOTION_ID));

			assertEquals(PROMOTION_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());

			verify(promotionRepo).findById(PROMOTION_ID);
			verifyNoInteractions(inventoryRepo);
			verifyNoMoreInteractions(promotionRepo);
			verifyNoInteractions(notificationRepo);
		}

		@Test
		@DisplayName("Valid: Deletes promotion")
		void deletePromotion_Valid() throws GroceryException {
			Promotion promotion = mapper.map(promotions.getFirst(), Promotion.class);
			List<InventoryItem> promotedItems = inventoryItems.stream()
					.filter(it -> it.getPromotion() != null && it.getPromotion().getId().equals(PROMOTION_ID)).toList();

			when(promotionRepo.findById(PROMOTION_ID)).thenReturn(Optional.of(promotion));
			when(inventoryRepo.findByPromotionId(PROMOTION_ID)).thenReturn(promotedItems);

			promotionService.deletePromotion(PROMOTION_ID);

			assertTrue(promotedItems.stream().allMatch(it -> it.getPromotion() == null));
			assertTrue(promotion.getIsDeleted());

			verify(promotionRepo).findById(PROMOTION_ID);
			verify(inventoryRepo).findByPromotionId(PROMOTION_ID);
			verify(notificationRepo).deleteNotificationsByInventoryItemIds(any());
//			verify(promotionRepo).delete(promotion);
		}
	}

	@Nested
	@DisplayName("updatePromotion")
	class UpdatePromotionTest {
		private static final Integer PROMOTION_ID = 9000;

		@Test
		@DisplayName("Throws: Promotion not found")
		void updatePromotion_Invalid_PromotionNotFound() {
			when(promotionRepo.findById(PROMOTION_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> promotionService.updatePromotion(PROMOTION_ID, any()));

			assertEquals(PROMOTION_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());

			verify(promotionRepo).findById(PROMOTION_ID);
			verifyNoInteractions(inventoryRepo);
			verifyNoMoreInteractions(userRepo);
			verifyNoInteractions(notificationRepo);
		}

		@Test
		@DisplayName("Valid: Updates promotion")
		void updatePromotion_Valid() throws GroceryException {
			Promotion promotion = promotions.getFirst();

			PromotionUpdateRequestDTO request = TestDataFactory.PromotionService.getPromotionUpdateRequest();

			when(promotionRepo.findById(PROMOTION_ID)).thenReturn(Optional.of(promotion));
			when(inventoryRepo.findByPromotionId(PROMOTION_ID)).thenReturn(inventoryItems);
			when(userRepo.findTargetUsers(anyInt(), anyDouble())).thenReturn(users);

			PromotionDTO actual = promotionService.updatePromotion(PROMOTION_ID, request);

			assertEquals(request.getName(), promotion.getName());
			assertEquals(request.getStartDate(), promotion.getStartDate());
			assertEquals(request.getEndDate(), promotion.getEndDate());
			assertEquals(request.getDescription(), promotion.getDescription());
			assertEquals(mapper.map(promotion, PromotionDTO.class), actual);

			verify(promotionRepo).findById(PROMOTION_ID);
			verify(notificationRepo).deletePromotionNotifications(PROMOTION_ID);
			verify(userRepo, times(inventoryItems.size())).findTargetUsers(anyInt(), anyDouble());
			verify(notificationRepo, times(inventoryItems.size() * users.size())).save(any());

		}
	}
	
	@Nested
	@DisplayName("getPromotionAnalytics")
	class GetPromotionAnalyticsTest{
		@Test
		@DisplayName("Valid: Returns promotion analytics")
		void getPromotionAnalytics_Valid() throws GroceryException {
			List<Promotion> promotionsList = mapper.map(promotions, new TypeToken<List<Promotion>>() {}.getType());
			List<InventoryItem> promotedItems = inventoryItems.stream().filter(it->it.getPromotion() != null).toList();
			
			List<DailyPromoUsage> dailyPromoUsage = TestDataFactory.PromotionService.getDailyPromoUsage();
			
			
			when(promotionRepo.findAllById(any())).thenReturn(promotionsList);
			when(purchaseListItemRepo.getDailyPromotionUsage(any(), any(), any())).thenReturn(dailyPromoUsage);
			when(inventoryRepo.findByPromotionId(anyInt())).thenReturn(promotedItems);
			when(purchaseListItemRepo.findByInventoryItemId(anyInt())).thenReturn(purchaseLists.getFirst().getPurchaseListItems());
			when(promotionRepo.getPromotionNames(any())).thenReturn(promotions.stream().map(p -> p.getName()).toList());
			
			AnalyticsRequestDTO analytics = new AnalyticsRequestDTO();
			analytics.setIds(List.of(9000l,9001l));
			analytics.setStartDate(LocalDate.now().minusMonths(1));
			analytics.setEndDate(LocalDate.now().plusDays(10));
			
			PromotionAnalyticsReportDTO actual = promotionService.getPromotionAnalytics(analytics, ADMIN_ID);
			
			assertNotNull(actual.getDailyPromotionUsage());
			assertNotNull(actual.getPerItemUsage());
			assertNotNull(actual.getPromotionNames());
			assertEquals(promotionsList.stream().map(pr->pr.getName()).toList(), actual.getPromotionNames());
		}
		
		@Test
		@DisplayName("Valid: Returns promotion analytics")
		void getPromotionAnalytics_Valid_StartDate() throws GroceryException {
			List<Promotion> promotionsList = mapper.map(promotions, new TypeToken<List<Promotion>>() {}.getType());
			List<InventoryItem> promotedItems = inventoryItems.stream().filter(it->it.getPromotion() != null).toList();
			
			List<DailyPromoUsage> dailyPromoUsage = TestDataFactory.PromotionService.getDailyPromoUsage();
			
			
			when(promotionRepo.findAllById(any())).thenReturn(promotionsList);
			when(purchaseListItemRepo.getDailyPromotionUsage(any(), any(), any())).thenReturn(dailyPromoUsage);
			when(inventoryRepo.findByPromotionId(anyInt())).thenReturn(promotedItems);
			when(purchaseListItemRepo.findByInventoryItemId(anyInt())).thenReturn(purchaseLists.getFirst().getPurchaseListItems());
			when(promotionRepo.getPromotionNames(any())).thenReturn(promotions.stream().map(p -> p.getName()).toList());
			
			AnalyticsRequestDTO analytics = new AnalyticsRequestDTO();
			analytics.setIds(List.of(9000l,9001l));
			analytics.setStartDate(LocalDate.now().minusMonths(1));
			
			PromotionAnalyticsReportDTO actual = promotionService.getPromotionAnalytics(analytics, ADMIN_ID);
			
			assertNotNull(actual.getDailyPromotionUsage());
			assertNotNull(actual.getPerItemUsage());
			assertNotNull(actual.getPromotionNames());
			assertEquals(promotionsList.stream().map(pr->pr.getName()).toList(), actual.getPromotionNames());
		}
		
		@Test
		@DisplayName("Valid: Returns promotion analytics")
		void getPromotionAnalytics_Valid_EndDate() throws GroceryException {
			List<Promotion> promotionsList = mapper.map(promotions, new TypeToken<List<Promotion>>() {}.getType());
			List<InventoryItem> promotedItems = inventoryItems.stream().filter(it->it.getPromotion() != null).toList();
			
			List<DailyPromoUsage> dailyPromoUsage = TestDataFactory.PromotionService.getDailyPromoUsage();
			
			
			when(promotionRepo.findAllById(any())).thenReturn(promotionsList);
			when(purchaseListItemRepo.getDailyPromotionUsage(any(), any(), any())).thenReturn(dailyPromoUsage);
			when(inventoryRepo.findByPromotionId(anyInt())).thenReturn(promotedItems);
			when(purchaseListItemRepo.findByInventoryItemId(anyInt())).thenReturn(purchaseLists.getFirst().getPurchaseListItems());
			when(promotionRepo.getPromotionNames(any())).thenReturn(promotions.stream().map(p -> p.getName()).toList());
			
			AnalyticsRequestDTO analytics = new AnalyticsRequestDTO();
			analytics.setIds(List.of(9000l,9001l));
			analytics.setEndDate(LocalDate.now().plusDays(10));
			
			PromotionAnalyticsReportDTO actual = promotionService.getPromotionAnalytics(analytics, ADMIN_ID);
			
			assertNotNull(actual.getDailyPromotionUsage());
			assertNotNull(actual.getPerItemUsage());
			assertNotNull(actual.getPromotionNames());
			assertEquals(promotionsList.stream().map(pr->pr.getName()).toList(), actual.getPromotionNames());
		}
	}
}
