package com.infy.grocerysync.service;

import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.NotificationDTO;
import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.NotificationType;
import com.infy.grocerysync.repository.NotificationRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

	@Autowired
	private NotificationRepository notificationRepository;

	private ModelMapper mapper = new ModelMapper();

	@Override
	public List<NotificationDTO> getAllNotifications(Integer userId) throws GroceryException {
		LocalDateTime futureDate = LocalDateTime.now().plusDays(2);

		return notificationRepository.getActiveNotifications(userId, futureDate).stream().map(n -> {
			NotificationDTO dto = new NotificationDTO();

			dto.setMessage(n.getMessage());
			dto.setExpiration(n.getExpiration());
			dto.setType(n.getType());
			dto.setId(n.getId());
			dto.setIsRead(false);
			if (n.getShoppingList() != null) {
				dto.setName(n.getShoppingList().getName());
			}else if(n.getInventoryItem() != null) {
				dto.setName(n.getInventoryItem().getPromotion().getName());
			}else if(n.getDeliverySchedule() != null) {
				dto.setName(n.getDeliverySchedule().getType().toString());
			}
			dto.setShoppingList(n.getShoppingList());

			return dto;

		}).toList();
	}

	@Override
	public void deleteNotification(Integer id) throws GroceryException {
		if (!notificationRepository.existsById(id)) {
			throw new GroceryException("SERVICE.NOTIFICATION.NOTIFICATION_NOT_FOUND", HttpStatus.NOT_FOUND);
		}
		notificationRepository.deleteById(id);
	}

	@Override
	public void readNotification(Integer notificationId) throws GroceryException {
		Notification notification = notificationRepository.findById(notificationId).orElseThrow(
				() -> new GroceryException("SERVICE.NOTIFICATION.NOTIFICATION_NOT_FOUND", HttpStatus.NOT_FOUND));

		notification.setIsRead(true);

	}

	@Override
	public void createRecurringNotifications(ShoppingList shoppingList) throws GroceryException {

		if (!Boolean.TRUE.equals(shoppingList.getIsRecurring())) {
			return;
		}

		LocalDateTime now = LocalDateTime.now();

		for (int i = 1; i <= shoppingList.getRecurringFrequency(); i++) {

			Notification notification = new Notification();

			notification.setUser(shoppingList.getUser());

			notification.setType(NotificationType.RECURRING_LIST);

			notification.setShoppingList(shoppingList);

			notification.setMessage(
					"Your shopping list \"" + shoppingList.getName() + "\" is due for purchase in two days.");

			LocalDateTime reminderDate;

			switch (shoppingList.getRecurringType()) {

			case WEEKLY:
				reminderDate = now.plusWeeks(i);
				break;

			case BIWEEKLY:
				reminderDate = now.plusWeeks(i * 2L);
				break;

			case MONTHLY:
				reminderDate = now.plusMonths(i);
				break;

			default:
				reminderDate = now.plusWeeks(i);
			}

			notification.setExpiration(reminderDate);

			notificationRepository.save(notification);
		}
	}

}
