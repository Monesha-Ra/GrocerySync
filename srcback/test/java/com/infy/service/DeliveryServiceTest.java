package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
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
import com.infy.grocerysync.dto.DeliveryScheduleDTO;
import com.infy.grocerysync.dto.DeliverySlotDTO;
import com.infy.grocerysync.dto.PurchaseListItemDTO;
import com.infy.grocerysync.dto.StoreDTO;
import com.infy.grocerysync.dto.request.ScheduleDeliveryDTO;
import com.infy.grocerysync.dto.response.AvailableSlotsDTO;
import com.infy.grocerysync.entity.DeliverySchedule;
import com.infy.grocerysync.entity.DeliverySlot;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.Promotion;
import com.infy.grocerysync.entity.PurchaseList;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.DeliveryStatus;
import com.infy.grocerysync.model.DeliveryType;
import com.infy.grocerysync.model.PromotionType;
import com.infy.grocerysync.model.UserRole;
import com.infy.grocerysync.repository.DeliveryScheduleRepository;
import com.infy.grocerysync.repository.DeliverySlotRepository;
import com.infy.grocerysync.repository.NotificationRepository;
import com.infy.grocerysync.repository.PurchaseListItemRepository;
import com.infy.grocerysync.repository.PurchaseListRepository;
import com.infy.grocerysync.repository.StoreRepository;
import com.infy.grocerysync.service.DeliveryService;
import com.infy.grocerysync.service.DeliveryServiceImpl;

@ExtendWith(MockitoExtension.class)
public class DeliveryServiceTest {

	@Mock
	private PurchaseListRepository purchaseListRepo;

	@Mock
	private PurchaseListItemRepository purchaseListItemRepo;

	@Mock
	private DeliverySlotRepository deliverySlotRepo;

	@Mock
	private DeliveryScheduleRepository deliveryScheduleRepo;

	@Mock
	private StoreRepository storeRepo;

	@Mock
	private NotificationRepository notificationRepo;

	@InjectMocks
	private DeliveryService deliveryService = new DeliveryServiceImpl();

	private List<User> users;
	private List<User> admins;
	private List<Store> stores;
	private List<PurchaseList> purchaseLists;
	private List<DeliverySchedule> deliverySchedules;

	private ModelMapper mapper = new ModelMapper();

	private static final String PURCHASE_LIST_NOT_FOUND = "SERVICE.DELIVERY.PURCHASE_LIST_NOT_FOUND";
	private static final String SCHEDULE_NOT_FOUND = "SERVICE.DELIVERY.SCHEDULE_NOT_FOUND";

	@BeforeEach
	void setUp() {
		User u1 = TestDataFactory.createUser(1000, "Target Admin", "admin@target.com", 0);
		User u2 = TestDataFactory.createUser(1001, "Walmart Admin", "admin@walmart.com", 0);
		User u3 = TestDataFactory.createUser(1002, "Nizam", "nizam@gs.com", 1);
		User u4 = TestDataFactory.createUser(1003, "Priya", "priya@gs.com", 1);
		users = List.of(u3, u4);
		admins = List.of(u1, u2);

		Product p1 = TestDataFactory.InventoryService.createProduct(3000, "Tomato");
		Product p2 = TestDataFactory.InventoryService.createProduct(3001, "Potato");
		Product p3 = TestDataFactory.InventoryService.createProduct(3002, "Apple");

		Store s1 = TestDataFactory.InventoryService.createStore(4000, "Target", u1);
		Store s2 = TestDataFactory.InventoryService.createStore(4001, "Walmart", u2);
		stores = List.of(s1, s2);

		Promotion pr1 = TestDataFactory.PromotionService.createPromotion(9000, "Summer Sale", s1,
				PromotionType.FLAT_DISCOUNT, 20.0);

		InventoryItem i1 = TestDataFactory.InventoryService.createInventoryItem(7000, s1, p1, 40, 50, null);
		InventoryItem i2 = TestDataFactory.InventoryService.createInventoryItem(7001, s2, p2, 60, 40, pr1);
		InventoryItem i3 = TestDataFactory.InventoryService.createInventoryItem(7002, s1, p2, 55, 40, null);
		InventoryItem i4 = TestDataFactory.InventoryService.createInventoryItem(7003, s2, p1, 50, 20, pr1);
		InventoryItem i5 = TestDataFactory.InventoryService.createInventoryItem(7004, s1, p3, 70, 50, null);

		PurchaseList pl1 = TestDataFactory.PurchaseListService.createPurchaseList(u3, i1);
		PurchaseList pl2 = TestDataFactory.PurchaseListService.createPurchaseList(u4, i2);
		purchaseLists = List.of(pl1, pl2);

		DeliverySchedule ds1 = TestDataFactory.DeliveryService.getDeliverySchedules(s1, pl1);
		deliverySchedules = List.of(ds1);

	}

	@Nested
	@DisplayName("getAllDeliverySlots")
	class GetAllDeliverySlotsTest {
		@Test
		@DisplayName("Throws: PurchaseListId not found")
		void getAllDeliverySlots_Invalid_PurchaseListNotFound() {
			Integer purchaseListId = 6000;

			when(purchaseListRepo.findById(purchaseListId)).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> deliveryService.getAllDeliverySlots(purchaseListId));

			assertEquals(PURCHASE_LIST_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
		}

		@Test
		@DisplayName("Valid: Returns relevant delivery slots")
		void getAllDeliverySlots_Valid() throws GroceryException {
			Store store = stores.getFirst();
			Integer purchaseListId = 6000;
			PurchaseList purchaseList = purchaseLists.getFirst();

			List<DeliverySlot> slots = TestDataFactory.DeliveryService.getDeliverySlots(store);

			when(purchaseListRepo.findById(purchaseListId)).thenReturn(Optional.of(purchaseList));
			when(deliverySlotRepo.findByStoreId(store.getId())).thenReturn(slots);

			AvailableSlotsDTO expectedSlot = new AvailableSlotsDTO();
			StoreDTO storeDTO = mapper.map(store, StoreDTO.class);
			expectedSlot.setStore(storeDTO);
			expectedSlot.setDeliverySlots(slots.stream().map(s -> {
				DeliverySlotDTO dto = mapper.map(s, DeliverySlotDTO.class);
				dto.setStore(null);
				return dto;
			}).toList());
			List<AvailableSlotsDTO> expected = List.of(expectedSlot);

			List<AvailableSlotsDTO> actual = deliveryService.getAllDeliverySlots(purchaseListId);

			assertEquals(expected, actual);

		}
	}

	@Nested
	@DisplayName("scheduleNewDelivery")
	class ScheduleNewDeliveryTest {
		@Test
		@DisplayName("Valid: Schedules the deliveries")
		void scheduleNewDelivery_Valid() throws GroceryException {
			Integer purchaseListId = 6000;
			Store store = stores.getFirst();
			PurchaseList purchaseList = purchaseLists.getFirst();

			ScheduleDeliveryDTO request = TestDataFactory.DeliveryService.getScheduleDeliveryRequest();

			DeliverySchedule sched = new DeliverySchedule(null, store, purchaseList, request.getDate(),
					request.getStartTime(), request.getEndTime(), request.getStatus(), request.getType(),
					LocalDateTime.now(), LocalDateTime.now());

			when(storeRepo.findById(anyInt())).thenReturn(Optional.of(store));
			when(purchaseListRepo.findById(purchaseListId)).thenReturn(Optional.of(purchaseList));
			when(deliveryScheduleRepo.save(any())).thenReturn(sched);

			List<DeliveryScheduleDTO> actual = deliveryService.scheduleNewDelivery(List.of(request));

			assertEquals(purchaseListId, actual.getFirst().getPurchaseListId());
			assertEquals(store.getName(), actual.getFirst().getStore().getName());
			assertEquals(DeliveryStatus.SCHEDULED, actual.getFirst().getStatus());
			assertNotNull(purchaseList.getPurchaseListItems().getFirst().getDeliverySchedule());

			verify(deliveryScheduleRepo).save(any(DeliverySchedule.class));
			verify(notificationRepo).save(any(Notification.class));

		}
	}

	@Nested
	@DisplayName("getAllSchedules")
	class GetAllSchedulesTest {
		@Test
		@DisplayName("Valid: Returns schedule for user")
		void getAllSchedules_Valid_User() throws GroceryException {
			Store store = stores.getFirst();
			PurchaseList purchaseList = purchaseLists.getFirst();
			User user = users.get(0);
			UserRole userRole = UserRole.USER;

			when(deliveryScheduleRepo.findByPurchaseListUserIdOrderByDate(user.getId())).thenReturn(deliverySchedules);
			when(purchaseListItemRepo.findByPurchaseListUserIdAndPurchaseListId(user.getId(), purchaseList.getId()))
					.thenReturn(purchaseList.getPurchaseListItems());

			List<DeliveryScheduleDTO> expected = mapper.map(deliverySchedules,
					new TypeToken<List<DeliveryScheduleDTO>>() {
					}.getType());
			expected = expected.stream().map(sc -> {
				DeliveryScheduleDTO dto = mapper.map(sc, DeliveryScheduleDTO.class);
				dto.setCustomerName(user.getName());
				dto.setPurchaseListItems(purchaseList.getPurchaseListItems().stream()
						.map(it -> mapper.map(it, PurchaseListItemDTO.class)).toList());
				if (sc.getType().equals(DeliveryType.DELIVERY))
					dto.setDeliveryAddress(user.getAddress());
				return dto;
			}).toList();

			List<DeliveryScheduleDTO> actual = deliveryService.getAllSchedules(user.getId(), userRole);

			assertEquals(expected, actual);
			verify(deliveryScheduleRepo).findByPurchaseListUserIdOrderByDate(user.getId());
			verify(purchaseListItemRepo).findByPurchaseListUserIdAndPurchaseListId(user.getId(), purchaseList.getId());
			verifyNoMoreInteractions(deliveryScheduleRepo);
			verifyNoMoreInteractions(purchaseListItemRepo);
		}

		@Test
		@DisplayName("Valid: Returns schedule for admin")
		void getAllSchedules_Valid_Admin() throws GroceryException {
			Store store = stores.getFirst();
			PurchaseList purchaseList = purchaseLists.getFirst();
			User user = admins.get(0);
			UserRole userRole = UserRole.ADMIN;

			when(deliveryScheduleRepo.findByStoreAdminIdOrderByDate(user.getId())).thenReturn(deliverySchedules);
			when(purchaseListItemRepo.findByInventoryItemStoreAdminIdAndPurchaseListId(user.getId(),
					purchaseList.getId())).thenReturn(purchaseList.getPurchaseListItems());

			List<DeliveryScheduleDTO> expected = mapper.map(deliverySchedules,
					new TypeToken<List<DeliveryScheduleDTO>>() {
					}.getType());
			expected = expected.stream().map(sc -> {
				DeliveryScheduleDTO dto = mapper.map(sc, DeliveryScheduleDTO.class);
				dto.setCustomerName(users.getFirst().getName());
				dto.setPurchaseListItems(purchaseList.getPurchaseListItems().stream()
						.map(it -> mapper.map(it, PurchaseListItemDTO.class)).toList());
				if (sc.getType().equals(DeliveryType.DELIVERY))
					dto.setDeliveryAddress(user.getAddress());
				return dto;
			}).toList();

			List<DeliveryScheduleDTO> actual = deliveryService.getAllSchedules(user.getId(), userRole);

			assertEquals(expected, actual);
			verify(deliveryScheduleRepo).findByStoreAdminIdOrderByDate(user.getId());
			verify(purchaseListItemRepo).findByInventoryItemStoreAdminIdAndPurchaseListId(user.getId(),
					purchaseList.getId());
			verifyNoMoreInteractions(deliveryScheduleRepo);
			verifyNoMoreInteractions(purchaseListItemRepo);
		}
	}

	@Nested
	@DisplayName("deleteSchedule")
	class DeleteScheduleTest {
		@Test
		@DisplayName("Throws: Schedule ID not found")
		void deleteSchedule_Invalid_NotFound() {
			when(deliveryScheduleRepo.findById(anyInt())).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class, () -> deliveryService.deleteSchedule(anyInt()));

			assertEquals(SCHEDULE_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
			verifyNoInteractions(notificationRepo);
		}

		@Test
		@DisplayName("Valid: Marks schedule as cancelled")
		void deleteSchedule_Valid() throws GroceryException {
			DeliverySchedule sched = deliverySchedules.getFirst();

			when(deliveryScheduleRepo.findById(anyInt())).thenReturn(Optional.of(sched));

			deliveryService.deleteSchedule(sched.getId());

			assertEquals(DeliveryStatus.CANCELLED, sched.getStatus());
			verify(deliveryScheduleRepo).findById(anyInt());
			verify(notificationRepo).deleteAllByDeliveryScheduleId(sched.getId());

		}
	}

	@Nested
	@DisplayName("completeDelivery")
	class CompleteDeliveryTest {
		@Test
		@DisplayName("Throws: Schedule ID not found")
		void deleteSchedule_Invalid_NotFound() {
			when(deliveryScheduleRepo.findById(anyInt())).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> deliveryService.completeDelivery(anyInt()));

			assertEquals(SCHEDULE_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
			verifyNoInteractions(notificationRepo);
		}

		@Test
		@DisplayName("Valid: Marks schedule as completed")
		void deleteSchedule_Valid() throws GroceryException {
			DeliverySchedule sched = deliverySchedules.getFirst();

			when(deliveryScheduleRepo.findById(anyInt())).thenReturn(Optional.of(sched));

			deliveryService.completeDelivery(sched.getId());

			assertEquals(DeliveryStatus.COMPLETED, sched.getStatus());
			verify(deliveryScheduleRepo).findById(anyInt());
			verify(notificationRepo).deleteAllByDeliveryScheduleId(sched.getId());

		}
	}

	@Nested
	@DisplayName("updateSchedule")
	class UpdateScheduleTest {
		private static Integer scheduleId = 60000;

		@Test
		@DisplayName("Throws: Schedule ID not found")
		void updateSchedule_Invalid_NotFound() {
			when(deliveryScheduleRepo.findById(anyInt())).thenReturn(Optional.empty());

			GroceryException ex = assertThrows(GroceryException.class,
					() -> deliveryService.updateSchedule(scheduleId, mapper.map(
							TestDataFactory.DeliveryService.getScheduleDeliveryRequest(), DeliveryScheduleDTO.class)));

			assertEquals(SCHEDULE_NOT_FOUND, ex.getMessage());
			assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
			verifyNoInteractions(notificationRepo);
			verifyNoInteractions(purchaseListItemRepo);
		}

		@Test
		@DisplayName("Valid: Updates schedule and notif")
		void updateSchedule_Valid_NotifUpdate() throws GroceryException {
			DeliverySchedule schedule = deliverySchedules.getFirst();
			DeliveryScheduleDTO scheduleRequest = TestDataFactory.DeliveryService.getScheduleUpdateRequest();
			Notification notification = TestDataFactory.DeliveryService.getNotification(schedule);
			String oldMessage = notification.getMessage();
			
			when(deliveryScheduleRepo.findById(scheduleId)).thenReturn(Optional.of(schedule));
			when(notificationRepo.findByDeliveryScheduleId(scheduleId)).thenReturn(Optional.of(notification));
			
			DeliveryScheduleDTO actual = deliveryService.updateSchedule(scheduleId, scheduleRequest);
			
			assertEquals(scheduleRequest.getDate(), actual.getDate());
			assertEquals(scheduleRequest.getStartTime(), actual.getStartTime());
			assertEquals(scheduleRequest.getEndTime(), actual.getEndTime());
			assertEquals(scheduleRequest.getType(), actual.getType());
			assertFalse(notification.getIsRead());
			assertNotEquals(oldMessage, notification.getMessage());
			
			verify(deliveryScheduleRepo).findById(scheduleId);
			verify(notificationRepo).findByDeliveryScheduleId(scheduleId);
			verify(notificationRepo).save(any(Notification.class));

		}
		
		@Test
		@DisplayName("Valid: Updates schedule and creates notif")
		void updateSchedule_Valid_NotifCreate() throws GroceryException {
			DeliverySchedule schedule = deliverySchedules.getFirst();
			DeliveryScheduleDTO scheduleRequest = TestDataFactory.DeliveryService.getScheduleUpdateRequest();
			
			when(deliveryScheduleRepo.findById(scheduleId)).thenReturn(Optional.of(schedule));
			when(notificationRepo.findByDeliveryScheduleId(scheduleId)).thenReturn(Optional.empty());
			
			DeliveryScheduleDTO actual = deliveryService.updateSchedule(scheduleId, scheduleRequest);
			
			assertEquals(scheduleRequest.getDate(), actual.getDate());
			assertEquals(scheduleRequest.getStartTime(), actual.getStartTime());
			assertEquals(scheduleRequest.getEndTime(), actual.getEndTime());
			assertEquals(scheduleRequest.getType(), actual.getType());
			
			verify(deliveryScheduleRepo).findById(scheduleId);
			verify(notificationRepo).findByDeliveryScheduleId(scheduleId);
			verify(notificationRepo).save(any(Notification.class));

		}
	}
}
