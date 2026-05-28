package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

import com.infy.factory.TestDataFactory;
import com.infy.grocerysync.dto.InventoryChangeLogDTO;
import com.infy.grocerysync.dto.InventoryItemDTO;
import com.infy.grocerysync.dto.PromotionDTO;
import com.infy.grocerysync.dto.request.AnalyticsRequestDTO;
import com.infy.grocerysync.dto.request.ProductSaleDTO;
import com.infy.grocerysync.dto.request.RawMapDTO;
import com.infy.grocerysync.dto.request.StockUpdateDTO;
import com.infy.grocerysync.dto.response.ProductAnalyticsReportDTO;
import com.infy.grocerysync.dto.response.ProductForUpdateDTO;
import com.infy.grocerysync.dto.response.StockUpdateReportDTO;
import com.infy.grocerysync.entity.InventoryChangeLog;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.entity.PriceHistory;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.Promotion;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.PromotionType;
import com.infy.grocerysync.repository.InventoryChangeLogRepository;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.repository.NotificationRepository;
import com.infy.grocerysync.repository.PriceHistoryRepository;
import com.infy.grocerysync.repository.PromotionRepository;
import com.infy.grocerysync.repository.StoreRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.service.InventoryService;
import com.infy.grocerysync.service.InventoryServiceImpl;
import com.infy.grocerysync.utility.ExcelUtil;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

	@Mock
	private InventoryItemRepository inventoryRepo;

	@Mock
	private InventoryChangeLogRepository inventoryChangeLogRepo;

	@Mock
	private StoreRepository storeRepo;

	@Mock
	private PromotionRepository promotionRepo;

	@Mock
	private UserRepository userRepo;

	@Mock
	private NotificationRepository notificationRepo;

	@Mock
	private PriceHistoryRepository priceHistoryRepo;

	@Mock
	private ExcelUtil excelUtil;

	@InjectMocks
	private InventoryService inventoryService = new InventoryServiceImpl();

	private List<User> users;
	private List<InventoryItem> inventoryItems;
	private List<Product> products;
	private List<Store> stores;
	private List<InventoryChangeLog> inventoryChangeLogs;
	private List<Promotion> promotions;

	private ModelMapper mapper = new ModelMapper();

	private static final String STORE_NOT_FOUND = "SERVICE.INVENTORY.STORE_NOT_FOUND";
	private static final String PRODUCT_NOT_FOUND = "SERVICE.INVENTORY.PRODUCT_NOT_FOUND";
	private static final String PROMOTION_NOT_FOUND = "SERVICE.INVENTORY.PROMOTION_NOT_FOUND";
	private static final String PROMOTION_EXPIRED = "SERVICE.INVENTORY.PROMOTION_EXPIRED";
	private static final String ITEM_NOT_FOUND = "SERVICE.INVENTORY.NOT_FOUND";
	private static final String PROMOTION_EXISTS = "SERVICE.INVENTORY.PROMOTION_EXISTS";
	private static final String SUSTAINABLE_NOT_FOUND = "SERVICE.INVENTORY.SUSTAINABLE_ITEMS_NOT_FOUND";
	private static final String ECO_NOT_FOUND = "SERVICE.INVENTORY.ECO_ITEMS_NOT_FOUND";

	private static final Integer ADMIN_ID = 4000;

	@BeforeEach
	void setUp() {
		User u1 = TestDataFactory.createUser(1000, "Target Admin", "admin@target.com", 0);
		User u2 = TestDataFactory.createUser(1001, "Walmart Admin", "admin@walmart.com", 0);
		User u3 = TestDataFactory.createUser(1002, "Nizam", "nizam@gs.com", 1);
		User u4 = TestDataFactory.createUser(1002, "Priya", "priya@gs.com", 1);
		users = List.of(u3, u4);

		Product p1 = TestDataFactory.InventoryService.createProduct(3000, "Tomato");
		Product p2 = TestDataFactory.InventoryService.createProduct(3001, "Potato");
		Product p3 = TestDataFactory.InventoryService.createProduct(3002, "Apple");
		products = List.of(p1, p2, p3);

		Store s1 = TestDataFactory.InventoryService.createStore(4000, "Target", u1);
		Store s2 = TestDataFactory.InventoryService.createStore(4001, "Walmart", u2);
		stores = List.of(s1, s2);

		Promotion pr1 = TestDataFactory.PromotionService.createPromotion(9000, "Summer Sale", s1, PromotionType.FLAT_DISCOUNT, 20.0);
		promotions = List.of(pr1);

		InventoryItem i1 = TestDataFactory.InventoryService.createInventoryItem(7000, s1, p1, 40, 50, null);
		InventoryItem i2 = TestDataFactory.InventoryService.createInventoryItem(7001, s2, p2, 60, 40, pr1);
		InventoryItem i3 = TestDataFactory.InventoryService.createInventoryItem(7002, s1, p2, 55, 40, null);
		InventoryItem i4 = TestDataFactory.InventoryService.createInventoryItem(7003, s2, p1, 50, 20, pr1);
		InventoryItem i5 = TestDataFactory.InventoryService.createInventoryItem(7004, s1, p3, 70, 50, null);
		inventoryItems = List.of(i1, i2, i3, i4, i5);

		InventoryChangeLog cl1 = TestDataFactory.InventoryService.createInventoryChangeLog(40000, i1, 40, 50, 50, 50,
				LocalDateTime.now());
		InventoryChangeLog cl2 = TestDataFactory.InventoryService.createInventoryChangeLog(40001, i1, 50, 55, 50, 30,
				LocalDateTime.now());
		InventoryChangeLog cl3 = TestDataFactory.InventoryService.createInventoryChangeLog(40002, i2, 60, 50, 40, 30,
				LocalDateTime.now());
		InventoryChangeLog cl4 = TestDataFactory.InventoryService.createInventoryChangeLog(40003, i3, 55, 50, 40, 50,
				LocalDateTime.now());
		inventoryChangeLogs = List.of(cl1, cl2, cl3, cl4);

	}

	@Nested
	@DisplayName("getInventoryChangeLogs")
	class GetInventoryChangeLogsTest {
		@Test
		@DisplayName("Valid: Returns all logs")
		void getInventoryChangeLog_Valid() throws GroceryException {

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(stores.get(0)));
			when(inventoryChangeLogRepo.findByInventoryItemStoreIdOrderByRecordedAtDesc(ADMIN_ID))
					.thenReturn(inventoryChangeLogs);

			List<InventoryChangeLogDTO> expected = inventoryChangeLogs.stream()
					.map(s -> new InventoryChangeLogDTO(s.getId(), s.getInventoryItem().getProduct().getId(),
							s.getInventoryItem().getProduct().getName(), s.getOldPrice(), s.getOldStock(),
							s.getNewPrice(), s.getNewStock(), s.getRecordedAt()))
					.toList();

			List<InventoryChangeLogDTO> actual = inventoryService.getInventoryChangeLog(ADMIN_ID);

			assertEquals(expected, actual);

			verify(inventoryChangeLogRepo).findByInventoryItemStoreIdOrderByRecordedAtDesc(ADMIN_ID);

		}

		@Test
		@DisplayName("Throws: Store ID not found")
		void getInventoryChangeLog_Invalid_StoreNotFound() throws GroceryException {

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.getInventoryChangeLog(ADMIN_ID));

			assertEquals(STORE_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
			verifyNoInteractions(inventoryChangeLogRepo);
		}
	}

	@Nested
	@DisplayName("getProductForUpdate")
	class GetProductForUpdateTest {

		@Test
		@DisplayName("Valid: Returns the existing product details")
		void getProductForUpdate_Valid() throws GroceryException {
			Integer productId = 3000;

			InventoryItem expectedItem = inventoryItems.get(0);
			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(stores.get(0)));
			when(inventoryRepo.findByProductIdAndStoreId(productId, stores.get(0).getId()))
					.thenReturn(Optional.of(expectedItem));

			ProductForUpdateDTO expectedProd = new ProductForUpdateDTO(expectedItem.getProduct().getId(),
					expectedItem.getProduct().getName(), expectedItem.getStock(), expectedItem.getPrice());

			ProductForUpdateDTO actual = inventoryService.getProductForUpdate(productId, ADMIN_ID);

			assertEquals(expectedProd, actual);
			verify(storeRepo).findByAdminId(ADMIN_ID);
			verify(inventoryRepo).findByProductIdAndStoreId(productId, stores.get(0).getId());

		}

		@Test
		@DisplayName("Throws: Product doesnt exist in the store")
		void getProductForUpdate_Invalid_ProductNotFound() throws GroceryException {
			Integer productId = 3015;

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(stores.get(0)));
			when(inventoryRepo.findByProductIdAndStoreId(productId, stores.get(0).getId()))
					.thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.getProductForUpdate(productId, ADMIN_ID));

			assertEquals(PRODUCT_NOT_FOUND, ex.getMessage());

		}

		@Test
		@DisplayName("Throws: Store ID not found")
		void getProductForUpdate_Invalid_StoreNotFound() throws GroceryException {
			Integer productId = 3000;

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.getProductForUpdate(productId, ADMIN_ID));

			assertEquals(STORE_NOT_FOUND, ex.getMessage());
			verifyNoInteractions(inventoryRepo);

		}
	}

	@Nested
	@DisplayName("getInventoryItems")
	class GetInventoryItemsTest {

		@Test
		@DisplayName("Valid: Returns inventoryitems of given promotionId")
		void getInventoryItems_Valid_FilterByPromotions() throws GroceryException {
			Integer promotionId = 9000;

			List<InventoryItem> expectedItemList = List.of(inventoryItems.get(1), inventoryItems.get(3));

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(stores.get(0)));
			when(inventoryRepo.findByPromotionId(promotionId)).thenReturn(expectedItemList);

			List<InventoryItemDTO> expected = mapper.map(expectedItemList, new TypeToken<List<InventoryItemDTO>>() {
			}.getType());
			List<InventoryItemDTO> actual = inventoryService.getInventoryItems(promotionId, ADMIN_ID);

			assertEquals(expected, actual);
			verify(storeRepo).findByAdminId(ADMIN_ID);
			verify(inventoryRepo).findByPromotionId(promotionId);
			verifyNoMoreInteractions(inventoryRepo);
		}

		@Test
		@DisplayName("Valid: Returns all inventory items")
		void getInventoryItems_Valid_All() throws GroceryException {
			Integer promotionId = null;
			Store store = stores.get(0);

			List<InventoryItem> expectedItems = inventoryItems.stream().filter(it -> it.getStore().equals(store))
					.toList();

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(store));
			when(inventoryRepo.findByStoreId(store.getId())).thenReturn(expectedItems);

			when(inventoryRepo.findLowSalesIds(Mockito.anyInt(), Mockito.any(LocalDateTime.class)))
					.thenReturn(List.of(7000));
			when(inventoryRepo.findOldHighStockIds(Mockito.anyInt(), Mockito.anyInt(), any(LocalDateTime.class)))
					.thenReturn(List.of(7000, 7002));

			List<Integer> suggestedIds = List.of(7000, 7002);

			List<InventoryItemDTO> expected = expectedItems.stream().map(it -> {
				InventoryItemDTO dto = mapper.map(it, InventoryItemDTO.class);
				dto.setIsSuggested(suggestedIds.contains(it.getId()));
				return dto;
			}).toList();

			List<InventoryItemDTO> actual = inventoryService.getInventoryItems(promotionId, ADMIN_ID);

			assertEquals(expected, actual);
			verify(storeRepo).findByAdminId(ADMIN_ID);
			verify(inventoryRepo).findByStoreId(store.getId());
			verify(inventoryRepo).findLowSalesIds(Mockito.anyInt(), Mockito.any(LocalDateTime.class));
			verify(inventoryRepo).findOldHighStockIds(Mockito.anyInt(), Mockito.anyInt(),
					Mockito.any(LocalDateTime.class));
		}

		@Test
		@DisplayName("Throws: Store ID not found")
		void getInventoryItems_Invalid_StoreNotFound() throws GroceryException {

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.getInventoryItems(null, ADMIN_ID));

			assertEquals(STORE_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
			verifyNoInteractions(inventoryRepo);
		}
	}

	@Nested
	@DisplayName("applyPromotion")
	class ApplyPromotionTest {

		private static final Integer PROMOTION_ID = 9000;
		private static final Integer INVENTORY_ITEM_ID = 7004;

		@Test
		@DisplayName("Throws: Promotion ID does not exist")
		void applyPromotion_Invalid_PromotionNotFound() {

			when(promotionRepo.findById(PROMOTION_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.applyPromotion(INVENTORY_ITEM_ID, PROMOTION_ID));

			assertEquals(PROMOTION_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
			verify(promotionRepo).findById(PROMOTION_ID);
			verifyNoInteractions(inventoryRepo);
			verifyNoInteractions(userRepo);
			verifyNoInteractions(notificationRepo);
		}

		@Test
		@DisplayName("Throws: Promotion expired")
		void applyPromotion_Invalid_PromotionExpired() {
			Promotion pr = mapper.map(promotions.getFirst(), Promotion.class);
			pr.setEndDate(LocalDateTime.now().minusDays(5));

			when(promotionRepo.findById(PROMOTION_ID)).thenReturn(Optional.of(pr));

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.applyPromotion(INVENTORY_ITEM_ID, PROMOTION_ID));

			assertEquals(PROMOTION_EXPIRED, ex.getMessage());
			assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
			verify(promotionRepo).findById(PROMOTION_ID);
			verifyNoInteractions(inventoryRepo);
			verifyNoInteractions(userRepo);
			verifyNoInteractions(notificationRepo);
		}

		@Test
		@DisplayName("Throws: InventoryItem does not exist")
		void applyPromotion_Invalid_ItemNotFound() {

			when(promotionRepo.findById(PROMOTION_ID)).thenReturn(Optional.of(promotions.getFirst()));
			when(inventoryRepo.findById(INVENTORY_ITEM_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.applyPromotion(INVENTORY_ITEM_ID, PROMOTION_ID));

			assertEquals(ITEM_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
			verify(promotionRepo).findById(PROMOTION_ID);
			verify(inventoryRepo).findById(INVENTORY_ITEM_ID);
			verifyNoInteractions(userRepo);
			verifyNoInteractions(notificationRepo);
		}

		@Test
		@DisplayName("Throws: InventoryItem is already promoted")
		void applyPromotion_Invalid_PromotionExists() {

			when(promotionRepo.findById(PROMOTION_ID)).thenReturn(Optional.of(promotions.getFirst()));
			when(inventoryRepo.findById(INVENTORY_ITEM_ID)).thenReturn(Optional.of(inventoryItems.get(1)));

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.applyPromotion(INVENTORY_ITEM_ID, PROMOTION_ID));

			assertEquals(PROMOTION_EXISTS, ex.getMessage());
			assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
			verify(promotionRepo).findById(PROMOTION_ID);
			verify(inventoryRepo).findById(INVENTORY_ITEM_ID);
			verifyNoInteractions(userRepo);
			verifyNoInteractions(notificationRepo);
		}

		@Test
		@DisplayName("Valid: Applies promotion to the item")
		void applyPromotion_Valid() throws GroceryException {

			Promotion pr = promotions.getFirst();
			InventoryItem ii = inventoryItems.getFirst();

			when(promotionRepo.findById(PROMOTION_ID)).thenReturn(Optional.of(pr));
			when(inventoryRepo.findById(INVENTORY_ITEM_ID)).thenReturn(Optional.of(ii));

			when(userRepo.findTargetUsers(INVENTORY_ITEM_ID, pr.getPercentage())).thenReturn(users);

			PromotionDTO actual = inventoryService.applyPromotion(INVENTORY_ITEM_ID, PROMOTION_ID);

			assertEquals(mapper.map(pr, PromotionDTO.class), actual);
			assertEquals(pr, ii.getPromotion());
			verify(promotionRepo).findById(PROMOTION_ID);
			verify(inventoryRepo).findById(INVENTORY_ITEM_ID);
			verify(userRepo).findTargetUsers(INVENTORY_ITEM_ID, pr.getPercentage());
			verify(notificationRepo, times(users.size())).save(any(Notification.class));

		}

	}

	@Nested
	@DisplayName("removePromotion")
	class RemovePromotionTest {

		private static final Integer INVENTORY_ITEM_ID = 7000;

		@Test
		@DisplayName("Throws: InventoryItem not found")
		void removePromotion_Invalid_ItemNotFound() {
			when(inventoryRepo.findById(INVENTORY_ITEM_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.removePromotion(INVENTORY_ITEM_ID));

			assertEquals(ITEM_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
			verify(inventoryRepo).findById(INVENTORY_ITEM_ID);
			verifyNoInteractions(notificationRepo);
		}

		@Test
		@DisplayName("Valid: Removes the promotion of the item")
		void removePromotion_Valid() throws GroceryException {
			InventoryItem ii = mapper.map(inventoryItems.get(1), InventoryItem.class);
			when(inventoryRepo.findById(INVENTORY_ITEM_ID)).thenReturn(Optional.of(ii));

			inventoryService.removePromotion(INVENTORY_ITEM_ID);

			assertNull(ii.getPromotion());
			verify(notificationRepo).deleteAllByInventoryItemId(INVENTORY_ITEM_ID);
		}
	}

	@Nested
	@DisplayName("getItemsBySustainability")
	class GetItemsBySustainabilityTest {
		private static final Integer MIN_SCORE = 50;

		@Test
		@DisplayName("Throws: No items found")
		void getItemsBySustainability_Invalid_Empty() {
			when(inventoryRepo.findBySustainabilityScoreGreaterThanEqual(MIN_SCORE)).thenReturn(List.of());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.getItemsBySustainability(MIN_SCORE));

			assertEquals(SUSTAINABLE_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
			verify(inventoryRepo).findBySustainabilityScoreGreaterThanEqual(MIN_SCORE);
		}

		@Test
		@DisplayName("Valid: Return sustainability alternatives")
		void getItemsBySustainability_Valid() throws GroceryException {
			when(inventoryRepo.findBySustainabilityScoreGreaterThanEqual(MIN_SCORE)).thenReturn(inventoryItems);

			List<InventoryItemDTO> expected = inventoryItems.stream().map(i -> {
				InventoryItemDTO dto = new InventoryItemDTO();
				dto.setId(i.getId());
				dto.setPrice(i.getPrice());
				dto.setStock(i.getStock());
				dto.setRating(i.getRating());
				dto.setCreatedAt(i.getCreatedAt());
				dto.setUpdatedAt(i.getUpdatedAt());
				dto.setPackagingType(i.getPackagingType());
				dto.setIsRecyclable(i.getIsRecyclable());
				dto.setSustainabilityScore(i.getSustainabilityScore());
				dto.setEcoLabel(i.getEcoLabel());
				dto.setStoreName(i.getStore() != null ? i.getStore().getName() : null);
				if (i.getProduct() != null) {
					dto.setName(i.getProduct().getName());
					dto.setBrand(i.getProduct().getBrand());
					dto.setCategory(i.getProduct().getCategory());
					dto.setProductId(i.getProduct().getId());
				}
				return dto;
			}).toList();

			List<InventoryItemDTO> actual = inventoryService.getItemsBySustainability(MIN_SCORE);

			assertEquals(expected, actual);
			verify(inventoryRepo).findBySustainabilityScoreGreaterThanEqual(MIN_SCORE);
		}
	}

	@Nested
	@DisplayName("getEcoFriendlyAlternatives")
	class GetEcoFriendlyAlternativesTest {

		private static final Integer INVENTORY_ITEM_ID = 7000;

		@Test
		@DisplayName("Throws: InventoryItem not found")
		void getEcoFriendlyAlternatives_Invalid_ItemNotFound() {
			when(inventoryRepo.findById(INVENTORY_ITEM_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.getEcoFriendlyAlternatives(INVENTORY_ITEM_ID));

			assertEquals(ITEM_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
			verify(inventoryRepo).findById(INVENTORY_ITEM_ID);
		}

		@Test
		@DisplayName("Throws: No items found")
		void getEcoFriendlyAlternatives_Invalid_Empty() {
			InventoryItem ii = inventoryItems.getFirst();

			when(inventoryRepo.findById(INVENTORY_ITEM_ID)).thenReturn(Optional.of(ii));
			when(inventoryRepo.findAlternatives(ii.getProduct().getId(), INVENTORY_ITEM_ID)).thenReturn(List.of());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.getEcoFriendlyAlternatives(INVENTORY_ITEM_ID));

			assertEquals(ECO_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
			verify(inventoryRepo).findById(INVENTORY_ITEM_ID);
			verify(inventoryRepo).findAlternatives(ii.getProduct().getId(), INVENTORY_ITEM_ID);
		}

		@Test
		@DisplayName("Valid: Return eco alternatives")
		void getEcoFriendlyAlternatives_Valid() throws GroceryException {
			InventoryItem ii = inventoryItems.getFirst();

			when(inventoryRepo.findById(INVENTORY_ITEM_ID)).thenReturn(Optional.of(ii));
			when(inventoryRepo.findAlternatives(ii.getProduct().getId(), INVENTORY_ITEM_ID)).thenReturn(inventoryItems);

			List<InventoryItemDTO> expected = inventoryItems.stream().map(i -> {
				InventoryItemDTO dto = new InventoryItemDTO();
				dto.setId(i.getId());
				dto.setPrice(i.getPrice());
				dto.setStock(i.getStock());
				dto.setRating(i.getRating());
				dto.setCreatedAt(i.getCreatedAt());
				dto.setUpdatedAt(i.getUpdatedAt());
				dto.setPackagingType(i.getPackagingType());
				dto.setIsRecyclable(i.getIsRecyclable());
				dto.setSustainabilityScore(i.getSustainabilityScore());
				dto.setEcoLabel(i.getEcoLabel());
				if (i.getProduct() != null) {
					dto.setName(i.getProduct().getName());
					dto.setBrand(i.getProduct().getBrand());
					dto.setCategory(i.getProduct().getCategory());
				}
				return dto;
			}).toList();

			List<InventoryItemDTO> actual = inventoryService.getEcoFriendlyAlternatives(INVENTORY_ITEM_ID);

			assertEquals(expected, actual);
			verify(inventoryRepo).findById(INVENTORY_ITEM_ID);
			verify(inventoryRepo).findAlternatives(ii.getProduct().getId(), INVENTORY_ITEM_ID);
		}
	}

	@Nested
	@DisplayName("getInventoryAnalytics")
	class GetInventoryAnalyticsTest {
		@Test
		@DisplayName("Valid: Returns product analytics")
		void getInventoryAnalytics_Valid() throws GroceryException {
			Store store = stores.getFirst();
			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(stores.getFirst()));

//			kpi
			Integer withPromoSales = 10000;
			Integer withoutPromoSales = 40000;
			Double averagePerList = 6000.0;
			Double globalAverage = 40000.0;

			when(inventoryRepo.findTotalSalesWithPromotion(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(withPromoSales);
			when(inventoryRepo.findTotalSalesWithoutPromotion(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(withoutPromoSales);
			when(inventoryRepo.findAveragePerPurchaseList(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(averagePerList);
			when(inventoryRepo.findGlobalAverageSale()).thenReturn(globalAverage);

			List<RawMapDTO> dailySales = TestDataFactory.InventoryService.getDailySaleMap("daily");
			List<RawMapDTO> dailyPromotedSales = TestDataFactory.InventoryService.getDailySaleMap("promoted");
			List<RawMapDTO> dailyUnpromotedSales = TestDataFactory.InventoryService.getDailySaleMap("unpromoted");

			when(inventoryRepo.findDailySales(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(dailySales);
			when(inventoryRepo.findDailySalesWithPromotion(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(dailyPromotedSales);
			when(inventoryRepo.findDailySalesWithoutPromotion(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(dailyUnpromotedSales);

//			popular by qty
			List<RawMapDTO> popularByQty = TestDataFactory.InventoryService.getPopularItemsMap("quantity");
			List<RawMapDTO> promotedPopularByQty = TestDataFactory.InventoryService.getPopularItemsMap("quantity");
			List<RawMapDTO> unpromotedPopularByQty = TestDataFactory.InventoryService.getPopularItemsMap("quantity");

			when(inventoryRepo.findPopularItemsByQuantity(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(popularByQty);
			when(inventoryRepo.findPromotedPopularItemsByQuantity(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(promotedPopularByQty);
			when(inventoryRepo.findUnpromotedPopularItemsByQuantity(anyInt(), any(LocalDate.class),
					any(LocalDate.class))).thenReturn(unpromotedPopularByQty);

//			popular by items
			List<RawMapDTO> popularByRevenue = TestDataFactory.InventoryService.getPopularItemsMap("revenue");
			List<RawMapDTO> promotedPopularByRevenue = TestDataFactory.InventoryService.getPopularItemsMap("revenue");
			List<RawMapDTO> unpromotedPopularByRevenue = TestDataFactory.InventoryService.getPopularItemsMap("revenue");

			when(inventoryRepo.findPopularItemsByRevenue(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(popularByRevenue);
			when(inventoryRepo.findPromotedPopularItemsByRevenue(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(promotedPopularByRevenue);
			when(inventoryRepo.findUnpromotedPopularItemsByRevenue(anyInt(), any(LocalDate.class),
					any(LocalDate.class))).thenReturn(unpromotedPopularByRevenue);

//			peak shopping times
			List<RawMapDTO> peakShoppingHours = TestDataFactory.InventoryService.getPeakShoppingTimesMap("times");
			List<RawMapDTO> peakShoppingDays = TestDataFactory.InventoryService.getPeakShoppingTimesMap("days");

			when(inventoryRepo.findPeakShoppingHours(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(peakShoppingHours);
			when(inventoryRepo.findPeakShoppingDay(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(peakShoppingDays);

			List<RawMapDTO> monthlySales = TestDataFactory.InventoryService.getMonthlySalesMap();

			when(inventoryRepo.findMonthlySales(anyInt())).thenReturn(monthlySales);

			AnalyticsRequestDTO analytics = new AnalyticsRequestDTO();
			LocalDate start = LocalDate.of(2026, 4, 20);
			LocalDate end = LocalDate.of(2026, 5, 12);
			analytics.setStartDate(start);
			analytics.setEndDate(end);

			ProductAnalyticsReportDTO actual = inventoryService.getInventoryAnalytics(store.getId(), analytics);

			assertEquals(withPromoSales + withoutPromoSales, actual.getSales().getTotalSales());
			assertEquals(ChronoUnit.DAYS.between(start, end) + 1, actual.getSales().getDailySales().size());
			assertNotNull(actual.getPopularItems());
			assertNotNull(actual.getPeakShoppingTimes());
			assertNotNull(actual.getSales());
			assertNotNull(actual.getTrends());
		}
	}

	@Nested
	@DisplayName("exportAnalyticsData")
	class ExportAnalyticsDataTest {
		@Test
		@DisplayName("Valid: Returns excel file with analytics data")
		void exportAnalyticsData_Valid() throws GroceryException {
			Store store = stores.getFirst();
			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(stores.getFirst()));

			List<RawMapDTO> dailySales = TestDataFactory.InventoryService.getDailySaleMap("daily");
			List<RawMapDTO> dailyPromotedSales = TestDataFactory.InventoryService.getDailySaleMap("promoted");
			List<RawMapDTO> dailyUnpromotedSales = TestDataFactory.InventoryService.getDailySaleMap("unpromoted");

			when(inventoryRepo.findDailySales(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(dailySales);
			when(inventoryRepo.findDailySalesWithPromotion(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(dailyPromotedSales);
			when(inventoryRepo.findDailySalesWithoutPromotion(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(dailyUnpromotedSales);

			List<RawMapDTO> monthlySales = TestDataFactory.InventoryService.getMonthlySalesMap();
			when(inventoryRepo.findMonthlySales(anyInt())).thenReturn(monthlySales);

			List<ProductSaleDTO> productSales = TestDataFactory.InventoryService.getProductSaleData();
			when(inventoryRepo.findPerProductSales(anyInt(), any(LocalDate.class), any(LocalDate.class)))
					.thenReturn(productSales);

			byte[] expected = new byte[10];

			when(excelUtil.buildAnalyticsReport(any(), any(), any())).thenReturn(expected);

			AnalyticsRequestDTO analytics = new AnalyticsRequestDTO();
			LocalDate start = LocalDate.of(2026, 4, 20);
			LocalDate end = LocalDate.of(2026, 5, 12);
			analytics.setStartDate(start);
			analytics.setEndDate(end);

			byte[] actual = inventoryService.exportAnalyticsData(store.getId(), analytics);

			assertNotNull(actual);
			assertTrue(actual.length > 0);
			assertEquals(expected, actual);
		}
	}

	@Nested
	@DisplayName("updateStockIndividual")
	class UpdateStockIndividualTest {

		private StockUpdateDTO stock = new StockUpdateDTO(null, 3000, 40, 30, true, null);

		@Test
		@DisplayName("Throws: Store ID not found")
		void updateStockIndividual_Invalid_StoreNotFound() {
			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.updateStockIndividual(any(StockUpdateDTO.class), ADMIN_ID));

			assertEquals(STORE_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
		}

		@Test
		@DisplayName("Throws: Product ID not found")
		void updateStockIndividual_Invalid_ProductNotFound() {
			Store store = stores.getFirst();

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(store));
			when(inventoryRepo.findByProductIdAndStoreId(stock.getProductId(), store.getId()))
					.thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.updateStockIndividual(stock, ADMIN_ID));

			assertEquals(PRODUCT_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
		}

		@Test
		@DisplayName("Valid: Updates both price and stock")
		void updateStockIndividual_Valid_Both() throws GroceryException {
			Store store = stores.getFirst();
			InventoryItem item = inventoryItems.getFirst();

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(store));
			when(inventoryRepo.findByProductIdAndStoreId(stock.getProductId(), store.getId()))
					.thenReturn(Optional.of(item));

			Boolean actual = inventoryService.updateStockIndividual(stock, ADMIN_ID);
			assertTrue(actual);
			assertEquals(stock.getPrice(), item.getPrice());
			assertEquals(stock.getStock(), item.getStock());
			verify(storeRepo).findByAdminId(ADMIN_ID);
			verify(inventoryRepo).findByProductIdAndStoreId(stock.getProductId(), store.getId());
			verify(inventoryChangeLogRepo).save(any(InventoryChangeLog.class));
			verify(priceHistoryRepo).save(any(PriceHistory.class));
		}

		@Test
		@DisplayName("Valid: Updates price")
		void updateStockIndividual_Valid_UpdatePrice() throws GroceryException {
			Store store = stores.getFirst();
			InventoryItem item = inventoryItems.getFirst();
			Integer originalStock = item.getStock();

			StockUpdateDTO updatePrice = mapper.map(stock, StockUpdateDTO.class);
			updatePrice.setStock(null);

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(store));
			when(inventoryRepo.findByProductIdAndStoreId(stock.getProductId(), store.getId()))
					.thenReturn(Optional.of(item));

			Boolean actual = inventoryService.updateStockIndividual(stock, ADMIN_ID);
			assertTrue(actual);
			assertEquals(stock.getPrice(), item.getPrice());
			assertEquals(originalStock, item.getStock());

			verify(storeRepo).findByAdminId(ADMIN_ID);
			verify(inventoryRepo).findByProductIdAndStoreId(stock.getProductId(), store.getId());
			verify(inventoryChangeLogRepo).save(any(InventoryChangeLog.class));
			verify(priceHistoryRepo).save(any(PriceHistory.class));
		}

//		
		@Test
		@DisplayName("Valid: Updates stock")
		void updateStockIndividual_Valid_UpdateStock() throws GroceryException {
			Store store = stores.getFirst();
			InventoryItem item = inventoryItems.getFirst();
			Integer originalPrice = item.getPrice();

			StockUpdateDTO updatePrice = mapper.map(stock, StockUpdateDTO.class);
			updatePrice.setPrice(null);

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(store));
			when(inventoryRepo.findByProductIdAndStoreId(stock.getProductId(), store.getId()))
					.thenReturn(Optional.of(item));

			Boolean actual = inventoryService.updateStockIndividual(stock, ADMIN_ID);
			assertTrue(actual);
			assertEquals(stock.getStock(), item.getStock());
			assertEquals(originalPrice, item.getPrice());

			verify(storeRepo).findByAdminId(ADMIN_ID);
			verify(inventoryRepo).findByProductIdAndStoreId(stock.getProductId(), store.getId());
			verify(inventoryChangeLogRepo).save(any(InventoryChangeLog.class));
			verifyNoInteractions(priceHistoryRepo);
		}
	}

	@Nested
	@DisplayName("updateStockInBulk")
	class UpdateStockInBulkTest {
		@Test
		@DisplayName("Throws: Store ID not found")
		void updateStockInBulk_Invalid_StoreNotFound() {
			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> inventoryService.updateStockInBulk(any(), ADMIN_ID));

			assertEquals(STORE_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
		}

		@Test
		@DisplayName("Invalid: Invalid row")
		void updateStockInBulk_Invalid_Row() throws GroceryException {
			Store store = stores.get(0);
			List<StockUpdateDTO> invalidParsedData = TestDataFactory.InventoryService.getParsedStockUpdateData("data_invalid");

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(store));
			when(excelUtil.parseFile(any())).thenReturn(invalidParsedData);

			List<StockUpdateReportDTO> actual = inventoryService.updateStockInBulk(any(), ADMIN_ID);

			assertNotNull(actual);
			assertEquals("Stock cannot be negative", actual.getFirst().getErrors().getFirst());
			verify(inventoryRepo, never()).findByProductIdAndStoreId(anyInt(), anyInt());
		}

		@Test
		@DisplayName("Invalid: Item not present")
		void updateStockInBulk_Invalid_ItemNotFound() throws GroceryException {
			Store store = stores.get(0);
			List<StockUpdateDTO> validParsedData = TestDataFactory.InventoryService.getParsedStockUpdateData("data_valid");

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(store));
			when(excelUtil.parseFile(any())).thenReturn(validParsedData);
			when(inventoryRepo.findByProductIdAndStoreId(validParsedData.getFirst().getProductId(), store.getId()))
					.thenReturn(Optional.empty());

			List<StockUpdateReportDTO> actual = inventoryService.updateStockInBulk(any(), ADMIN_ID);

			assertNotNull(actual);
			assertEquals("Product is not present in this store", actual.getFirst().getErrors().getFirst());
			verify(inventoryRepo).findByProductIdAndStoreId(anyInt(), anyInt());
		}
		
		@Test
		@DisplayName("Valid: Update stock and price")
		void updateStockInBulk_Valid_StockAndPrice() throws GroceryException {
			Store store = stores.get(0);
			InventoryItem item = inventoryItems.getFirst();
			LocalDateTime lastUpdated = item.getStockUpdatedAt();
			List<StockUpdateDTO> validParsedData = TestDataFactory.InventoryService.getParsedStockUpdateData("stock_price");

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(store));
			when(excelUtil.parseFile(any())).thenReturn(validParsedData);
			when(inventoryRepo.findByProductIdAndStoreId(validParsedData.getFirst().getProductId(), store.getId()))
					.thenReturn(Optional.of(item));

			List<StockUpdateReportDTO> actual = inventoryService.updateStockInBulk(any(), ADMIN_ID);

			assertNotNull(actual);
			assertEquals(validParsedData.getFirst().getStock(), item.getStock());
			assertEquals(validParsedData.getFirst().getPrice(), item.getPrice());
			assertTrue(item.getStockUpdatedAt().isAfter(lastUpdated));
			
			verify(inventoryRepo).findByProductIdAndStoreId(anyInt(), anyInt());
			verify(priceHistoryRepo).save(any(PriceHistory.class));
			verify(inventoryChangeLogRepo).save(any(InventoryChangeLog.class));
		}
		
		@Test
		@DisplayName("Valid: Update stock")
		void updateStockInBulk_Valid_Stock() throws GroceryException {
			Store store = stores.get(0);
			InventoryItem item = inventoryItems.getFirst();
			LocalDateTime lastUpdated = item.getStockUpdatedAt();
			Integer originalPrice = item.getPrice();
			List<StockUpdateDTO> validParsedData = TestDataFactory.InventoryService.getParsedStockUpdateData("stock");

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(store));
			when(excelUtil.parseFile(any())).thenReturn(validParsedData);
			when(inventoryRepo.findByProductIdAndStoreId(validParsedData.getFirst().getProductId(), store.getId()))
					.thenReturn(Optional.of(item));

			List<StockUpdateReportDTO> actual = inventoryService.updateStockInBulk(any(), ADMIN_ID);

			assertNotNull(actual);
			assertEquals(validParsedData.getFirst().getStock(), item.getStock());
			assertEquals(originalPrice, item.getPrice());
			assertTrue(item.getStockUpdatedAt().isAfter(lastUpdated));
			
			verify(inventoryRepo).findByProductIdAndStoreId(anyInt(), anyInt());
			verifyNoInteractions(priceHistoryRepo);
			verify(inventoryChangeLogRepo).save(any(InventoryChangeLog.class));
		}
		
		@Test
		@DisplayName("Valid: Update price")
		void updateStockInBulk_Valid_Price() throws GroceryException {
			Store store = stores.get(0);
			InventoryItem item = inventoryItems.getFirst();
			LocalDateTime lastUpdated = item.getStockUpdatedAt();
			Integer originalStock = item.getStock();
			List<StockUpdateDTO> validParsedData = TestDataFactory.InventoryService.getParsedStockUpdateData("price");

			when(storeRepo.findByAdminId(ADMIN_ID)).thenReturn(Optional.of(store));
			when(excelUtil.parseFile(any())).thenReturn(validParsedData);
			when(inventoryRepo.findByProductIdAndStoreId(validParsedData.getFirst().getProductId(), store.getId()))
					.thenReturn(Optional.of(item));

			List<StockUpdateReportDTO> actual = inventoryService.updateStockInBulk(any(), ADMIN_ID);

			assertNotNull(actual);
			assertEquals(validParsedData.getFirst().getPrice(), item.getPrice());
			assertEquals(originalStock, item.getStock());
			assertTrue(item.getStockUpdatedAt().isAfter(lastUpdated));
			
			verify(inventoryRepo).findByProductIdAndStoreId(anyInt(), anyInt());
			verify(priceHistoryRepo).save(any(PriceHistory.class));
			verify(inventoryChangeLogRepo).save(any(InventoryChangeLog.class));
		}
	}
	
	@Nested
	@DisplayName("getPromotedInventoryItems")
	class GetPromotedInventoryItemsTest{
		@Test
		@DisplayName("Valid: Returns promoted items")
		void getPromotedInventoryItems_Valid() {
			when(inventoryRepo.findByPromotion_IdIsNotNull()).thenReturn(inventoryItems);
			
			List<InventoryItemDTO> actual = inventoryService.getPromotedInventoryItems();
			
			List<InventoryItemDTO> expected = mapper.map(inventoryItems, new TypeToken<List<InventoryItemDTO>>() {}.getType());
			
			assertEquals(expected, actual);
			verify(inventoryRepo).findByPromotion_IdIsNotNull();
		}
	}
}
