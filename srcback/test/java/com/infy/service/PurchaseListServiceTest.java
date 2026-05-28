package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;

import com.infy.factory.TestDataFactory;
import com.infy.grocerysync.dto.InventoryItemDTO;
import com.infy.grocerysync.dto.PromotionDTO;
import com.infy.grocerysync.dto.PurchaseListDTO;
import com.infy.grocerysync.dto.PurchaseListItemDTO;
import com.infy.grocerysync.dto.PurchaseListItemRequestDTO;
import com.infy.grocerysync.dto.SpendingHistoryDTO;
import com.infy.grocerysync.dto.response.PurchaseHistoryDTO;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.Promotion;
import com.infy.grocerysync.entity.PurchaseList;
import com.infy.grocerysync.entity.PurchaseListItem;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.PromotionType;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.repository.PurchaseListItemRepository;
import com.infy.grocerysync.repository.PurchaseListRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.service.PurchaseListService;
import com.infy.grocerysync.service.PurchaseListServiceImpl;

@ExtendWith(MockitoExtension.class)
class PurchaseListServiceTest {

	@Mock
	private PurchaseListRepository purchaseListRepo;

	@Mock
	private UserRepository userRepo;

	@Mock
	private InventoryItemRepository inventoryRepo;

	@Mock
	private PurchaseListItemRepository purchaseListItemRepo;

	@InjectMocks
	private PurchaseListService purchaseListService = new PurchaseListServiceImpl();

	private List<Promotion> promotions;
	private List<Store> stores;
	private List<InventoryItem> inventoryItems;
	private List<User> users;
	private List<User> admins;
	private List<PurchaseList> purchaseLists;

	private ModelMapper mapper = new ModelMapper();

	private static final String PURCHASE_LIST_NOT_FOUND = "SERVICE.PURCHASE_LIST.PURCHASE_LIST_NOT_FOUND";
	private static final String USER_NOT_FOUND = "SERVICE.PURCHASE_LIST.USER_NOT_FOUND";
	private static final String ITEM_NOT_FOUND = "SERVICE.PURCHASE_LIST.ITEM_NOT_FOUND";

	@BeforeEach
	void setup() {
		User u1 = TestDataFactory.createUser(1000, "Target Admin", "admin@target.com", 0);
		User u2 = TestDataFactory.createUser(1001, "Walmart Admin", "admin@walmart.com", 0);
		User u3 = TestDataFactory.createUser(1002, "Nizam", "nizam@gs.com", 1);
		User u4 = TestDataFactory.createUser(1003, "Priya", "priya@gs.com", 1);
		admins = List.of(u1, u2);
		users = List.of(u3, u4);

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

		PurchaseList pl1 = TestDataFactory.PurchaseListService.createPurchaseList(u3, i1); // promoted
		PurchaseList pl2 = TestDataFactory.PurchaseListService.createPurchaseList(u4, i3); // unpromoted
		purchaseLists = List.of(pl1, pl2);
	}

	@Nested
	@DisplayName("getPurchaseList")
	class GetPurchaseListTest {

		private static final Integer PURCHASE_LIST_ID = 6000;

		@Test
		@DisplayName("Throws: PurchaseList not found")
		void getPurchaseList_Invalid_PurchaseList_NotFound() {
			when(purchaseListRepo.findById(PURCHASE_LIST_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> purchaseListService.getPurchaseList(PURCHASE_LIST_ID));

			assertEquals(PURCHASE_LIST_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
		}

		@Test
		@DisplayName("Valid: Promoted item")
		void getPurchaseList_Valid_Promoted() throws GroceryException {
			PurchaseList purchaseList = purchaseLists.getFirst();

			when(purchaseListRepo.findById(PURCHASE_LIST_ID)).thenReturn(Optional.of(purchaseList));

			PurchaseListDTO expected = mapper.map(purchaseList, PurchaseListDTO.class);
			expected.setUser(null);

			PurchaseListDTO actual = purchaseListService.getPurchaseList(PURCHASE_LIST_ID);

			assertEquals(expected, actual);

			verify(purchaseListRepo).findById(PURCHASE_LIST_ID);
		}

		@Test
		@DisplayName("Valid: Unpromoted item")
		void getPurchaseList_Valid_Unpromoted() throws GroceryException {
			PurchaseList purchaseList = purchaseLists.getLast();

			when(purchaseListRepo.findById(PURCHASE_LIST_ID)).thenReturn(Optional.of(purchaseList));

			PurchaseListDTO expected = mapper.map(purchaseList, PurchaseListDTO.class);
			expected.setUser(null);

			PurchaseListDTO actual = purchaseListService.getPurchaseList(PURCHASE_LIST_ID);

			assertEquals(expected, actual);

			verify(purchaseListRepo).findById(PURCHASE_LIST_ID);
		}
	}

	@Nested
	@DisplayName("createPurchaseList")
	class CreatePurchaseListTest {
		private static final Integer USER_ID = 1002;

		@Test
		@DisplayName("Throws: User not found")
		void createPurchaseList_InValid_UserNotFound() {
			when(userRepo.findById(USER_ID)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> purchaseListService.createPurchaseList(any(), USER_ID));

			assertEquals(USER_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
		}

		@Test
		@DisplayName("Throws: Item not found")
		void createPurchaseList_Invalid_ItemNotFound() {
			List<PurchaseListItemRequestDTO> request = TestDataFactory.PurchaseListService
					.getCreatePurchaseListRequest();
			when(userRepo.findById(USER_ID)).thenReturn(Optional.of(users.getFirst()));
			when(inventoryRepo.findByProductIdAndStoreId(anyInt(), anyInt())).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> purchaseListService.createPurchaseList(request, USER_ID));

			assertEquals(ITEM_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
		}

		@Test
		@DisplayName("Valid: Creates purchase list with items")
		void createPurchaseList_Valid() throws GroceryException {
			List<PurchaseListItemRequestDTO> request = TestDataFactory.PurchaseListService
					.getCreatePurchaseListRequest();
			User user = users.getFirst();
			InventoryItem item = inventoryItems.getFirst();
			PurchaseList pl = TestDataFactory.PurchaseListService.createPurchaseList(user, null);

			when(userRepo.findById(USER_ID)).thenReturn(Optional.of(user));
			when(inventoryRepo.findByProductIdAndStoreId(anyInt(), anyInt())).thenReturn(Optional.of(item));
			when(purchaseListRepo.save(any())).thenReturn(pl);

			PurchaseListDTO actual = purchaseListService.createPurchaseList(request, USER_ID);

			assertNotNull(actual.getId());
			assertNotEquals(0, actual.getTotalAmount());

			verify(userRepo).findById(USER_ID);
			verify(inventoryRepo, times(request.size())).findByProductIdAndStoreId(request.getFirst().getProductId(),
					request.getFirst().getStoreId());
			verify(purchaseListItemRepo).save(any(PurchaseListItem.class));

		}
	}

	@Nested
	@DisplayName("getSpendingHistory")
	class GetSpendingHistoryTest {
		@Test
		@DisplayName("Valid: Returns spending history")
		void getSpendingHistory_Valid() throws GroceryException {
			when(purchaseListRepo.findByUserIdAndCreatedAtBetween(anyInt(), any(LocalDateTime.class),
					any(LocalDateTime.class))).thenReturn(purchaseLists);

			List<SpendingHistoryDTO> expected = purchaseLists.stream()
					.map(pl -> new SpendingHistoryDTO(pl.getCreatedAt().toLocalDate().toString(), pl.getTotalAmount()))
					.toList();

			List<SpendingHistoryDTO> actual = purchaseListService.getSpendingHistory(users.getFirst().getId(),
					LocalDateTime.now().minusDays(7), LocalDateTime.now());

			assertEquals(expected, actual);
			verify(purchaseListRepo).findByUserIdAndCreatedAtBetween(anyInt(), any(LocalDateTime.class),
					any(LocalDateTime.class));
		}
	}

	@Nested
	@DisplayName("getAllPurchaseListByUser")
	class GetAllPurchaseListByUserTest {
		@Test
		@DisplayName("Valid: Returns purchase lists for logged in user")
		void getAllPurchaseListByUser_Valid() {
			when(purchaseListRepo.findByUserId(anyInt())).thenReturn(purchaseLists);

			List<PurchaseListDTO> expectedList = purchaseLists.stream().map(purchaseList -> {

				PurchaseListDTO listDto = new PurchaseListDTO();
				listDto.setId(purchaseList.getId());
				listDto.setCreatedAt(purchaseList.getCreatedAt());
				listDto.setTotalAmount(purchaseList.getTotalAmount());

				List<PurchaseListItemDTO> itemDtos = purchaseList.getPurchaseListItems().stream().map(pit -> {
					PurchaseListItemDTO itemDto = new PurchaseListItemDTO();
					itemDto.setId(pit.getId());
					itemDto.setCreatedAt(pit.getCreatedAt());
					itemDto.setPriceAtPurchase(pit.getPriceAtPurchase());
					itemDto.setQuantity(pit.getQuantity());

					itemDto.setInventoryItem(mapper.map(pit.getInventoryItem(), InventoryItemDTO.class));
					if (pit.getAppliedPromotion() != null) {
						itemDto.setAppliedPromotion(mapper.map(pit.getAppliedPromotion(), PromotionDTO.class));
					}

					return itemDto;
				}).toList();

				listDto.setPurchaseListItems(itemDtos);

				return listDto;
			}).toList();

			PurchaseHistoryDTO actual = purchaseListService.getAllPurchaseListByUser(1002);
			
			assertEquals(1002, actual.getUserId());
			assertEquals(expectedList, actual.getPurchaseLists());
		}
	}
}
