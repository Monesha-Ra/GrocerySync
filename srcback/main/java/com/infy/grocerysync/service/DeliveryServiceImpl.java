package com.infy.grocerysync.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.DeliveryScheduleDTO;
import com.infy.grocerysync.dto.DeliverySlotDTO;
import com.infy.grocerysync.dto.PurchaseListItemDTO;
import com.infy.grocerysync.dto.StoreDTO;
import com.infy.grocerysync.dto.request.ScheduleDeliveryDTO;
import com.infy.grocerysync.dto.response.AvailableSlotsDTO;
import com.infy.grocerysync.entity.DeliverySchedule;
import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.entity.PurchaseList;
import com.infy.grocerysync.entity.PurchaseListItem;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.DeliveryStatus;
import com.infy.grocerysync.model.DeliveryType;
import com.infy.grocerysync.model.NotificationType;
import com.infy.grocerysync.model.UserRole;
import com.infy.grocerysync.repository.DeliveryScheduleRepository;
import com.infy.grocerysync.repository.DeliverySlotRepository;
import com.infy.grocerysync.repository.NotificationRepository;
import com.infy.grocerysync.repository.PurchaseListItemRepository;
import com.infy.grocerysync.repository.PurchaseListRepository;
import com.infy.grocerysync.repository.StoreRepository;
import com.infy.grocerysync.utility.NotificationBuilder;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class DeliveryServiceImpl implements DeliveryService {

	@Autowired
	private StoreRepository storeRepository;

	@Autowired
	private DeliverySlotRepository deliverySlotRepository;

	@Autowired
	private DeliveryScheduleRepository deliveryScheduleRepository;

	@Autowired
	private PurchaseListRepository purchaseListRepository;

	@Autowired
	private NotificationRepository notificationRespository;

	@Autowired
	private PurchaseListItemRepository purchaseListItemRepository;

	private ModelMapper mapper = new ModelMapper();

	@Override
	public List<AvailableSlotsDTO> getAllDeliverySlots(Integer purchaseListId) throws GroceryException {
		List<PurchaseListItem> purchaseItems = purchaseListRepository.findById(purchaseListId)
				.orElseThrow(
						() -> new GroceryException("SERVICE.DELIVERY.PURCHASE_LIST_NOT_FOUND", HttpStatus.NOT_FOUND))
				.getPurchaseListItems();

		Set<Store> selectedStores = purchaseItems.stream().map(p -> p.getInventoryItem().getStore())
				.collect(Collectors.toSet());

		List<AvailableSlotsDTO> result = new ArrayList<>();

		for (Store store : selectedStores) {
			AvailableSlotsDTO slot = new AvailableSlotsDTO();
			slot.setStore(mapper.map(store, StoreDTO.class));
			slot.setDeliverySlots(deliverySlotRepository.findByStoreId(store.getId()).stream().map(ds -> {
				DeliverySlotDTO dto = mapper.map(ds, DeliverySlotDTO.class);
				dto.setStore(null);
				return dto;
			}).toList());
			result.add(slot);
		}

		return result;

	}

	@Override
	public List<DeliveryScheduleDTO> scheduleNewDelivery(List<ScheduleDeliveryDTO> schedules) throws GroceryException {
//		for each store
		System.out.println(schedules);
		return schedules.stream().map(sc -> {
			Store store = storeRepository.findById(sc.getStoreId()).get();
			PurchaseList purchaseList = purchaseListRepository.findById(sc.getPurchaseListId()).get();

//			create schedule
			DeliverySchedule sched = new DeliverySchedule(null, store, purchaseList, sc.getDate(), sc.getStartTime(),
					sc.getEndTime(), DeliveryStatus.SCHEDULED, sc.getType(), LocalDateTime.now(), LocalDateTime.now());
			sched = deliveryScheduleRepository.save(sched);

//			set delivery schedule for each PLI
			List<PurchaseListItem> plis = purchaseList.getPurchaseListItems().stream()
					.filter(pli -> pli.getInventoryItem().getStore().equals(store)).toList();

			for (PurchaseListItem pli : plis) {
				pli.setDeliverySchedule(sched);
			}

//			build notification
			Notification notification = NotificationBuilder.buildDeliveryNotification(sched, purchaseList, store);
			notificationRespository.save(notification);

			return mapper.map(sched, DeliveryScheduleDTO.class);

		}).toList();
	}

	@Override
	public List<DeliveryScheduleDTO> getAllSchedules(Integer userId, UserRole userRole) throws GroceryException {
		List<DeliverySchedule> schedules = switch (userRole) {
		case USER -> deliveryScheduleRepository.findByPurchaseListUserIdOrderByDate(userId);
		case ADMIN -> deliveryScheduleRepository.findByStoreAdminIdOrderByDate(userId);
		};

		return schedules.stream().map(sc -> {
			DeliveryScheduleDTO dto = mapper.map(sc, DeliveryScheduleDTO.class);
			dto.setPurchaseListId(sc.getPurchaseList().getId());
			List<PurchaseListItem> items = switch (userRole) {
			case ADMIN -> purchaseListItemRepository.findByInventoryItemStoreAdminIdAndPurchaseListId(userId,
					sc.getPurchaseList().getId());
			case USER -> purchaseListItemRepository.findByPurchaseListUserIdAndPurchaseListId(userId,
					sc.getPurchaseList().getId());
			};
			dto.setPurchaseListItems(items.stream().map(it -> mapper.map(it, PurchaseListItemDTO.class)).toList());
			dto.setCustomerName(sc.getPurchaseList().getUser().getName());
			if (sc.getType().equals(DeliveryType.DELIVERY))
				dto.setDeliveryAddress(sc.getPurchaseList().getUser().getAddress());
			return dto;
		}).toList();
	}

	@Override
	public DeliveryScheduleDTO updateSchedule(Integer deliveryScheduleId, DeliveryScheduleDTO schedule)
			throws GroceryException {
		DeliverySchedule existingSchedule = deliveryScheduleRepository.findById(deliveryScheduleId)
				.orElseThrow(() -> new GroceryException("SERVICE.DELIVERY.SCHEDULE_NOT_FOUND", HttpStatus.NOT_FOUND));

		existingSchedule.setDate(schedule.getDate());
		existingSchedule.setStartTime(schedule.getStartTime());
		existingSchedule.setEndTime(schedule.getEndTime());
		existingSchedule.setType(schedule.getType());

		Notification notification = notificationRespository.findByDeliveryScheduleId(deliveryScheduleId).orElse(null);
		if (notification != null) {
			String newMessage = NotificationBuilder.buildUpdateScheduleNotificationMessage(
					existingSchedule.getType().toString(), existingSchedule.getDate(), existingSchedule.getStartTime(),
					existingSchedule.getEndTime(),
					purchaseListItemRepository.countByDeliveryScheduleId(deliveryScheduleId),
					existingSchedule.getStore().getName());
			notification.setMessage(newMessage);
			notification.setIsRead(false);
			notificationRespository.save(notification);
		} else {
			Notification newNotification = NotificationBuilder.buildDeliveryNotification(existingSchedule,
					existingSchedule.getPurchaseList(), existingSchedule.getStore());
			notificationRespository.save(newNotification);
		}

		return mapper.map(existingSchedule, DeliveryScheduleDTO.class);

	}

	@Override
	public void deleteSchedule(Integer scheduleId) throws GroceryException {
		DeliverySchedule existingSchedule = deliveryScheduleRepository.findById(scheduleId)
				.orElseThrow(() -> new GroceryException("SERVICE.DELIVERY.SCHEDULE_NOT_FOUND", HttpStatus.NOT_FOUND));

		existingSchedule.setStatus(DeliveryStatus.CANCELLED);
		notificationRespository.deleteAllByDeliveryScheduleId(scheduleId);
	}

	@Override
	public void completeDelivery(Integer scheduleId) throws GroceryException {
		DeliverySchedule existingSchedule = deliveryScheduleRepository.findById(scheduleId)
				.orElseThrow(() -> new GroceryException("SERVICE.DELIVERY.SCHEDULE_NOT_FOUND", HttpStatus.NOT_FOUND));

		existingSchedule.setStatus(DeliveryStatus.COMPLETED);
		notificationRespository.deleteAllByDeliveryScheduleId(scheduleId);

	}

}
