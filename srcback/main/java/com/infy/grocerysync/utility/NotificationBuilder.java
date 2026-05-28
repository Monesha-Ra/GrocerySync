package com.infy.grocerysync.utility;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import com.infy.grocerysync.entity.DeliverySchedule;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.entity.Promotion;
import com.infy.grocerysync.entity.PurchaseList;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.model.DeliveryType;
import com.infy.grocerysync.model.NotificationType;

public class NotificationBuilder {

	private static String formatDateTime(LocalDate date) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE MMMM dd, yyyy");
		return formatter.format(date);
	}

	private static String formatDateTime(LocalDateTime datetime) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy hh:mm a");
		return formatter.format(datetime);
	}

	private static String formatDateTime(LocalTime time) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
		return formatter.format(time);
	}

	private static String getPromotionMessageTemplate(Promotion promotion, String productName, String storeName) {
		return switch (promotion.getType()) {
		case BUY_1_GET_1 -> String.format("%s: Buy one get one offer for %s at %s till %s.", promotion.getName(),
				productName, storeName, formatDateTime(promotion.getEndDate()));
		case BUY_2_GET_OFF ->
			String.format("%s: Buy 2 %s at %s and get a discount of %s%%. Offer valid till %s", promotion.getName(),
					productName, storeName, promotion.getPercentage(), formatDateTime(promotion.getEndDate()));
		case BUY_3_GET_OFF ->
			String.format("%s: Buy 3 %s at %s and get a discount of %s%%. Offer valid till %s", promotion.getName(),
					productName, storeName, promotion.getPercentage(), formatDateTime(promotion.getEndDate()));
		case FLAT_DISCOUNT -> String.format("%s: Flat %s%% off for %s at %s till %s",promotion.getName(), promotion.getPercentage(),
				 productName, storeName, formatDateTime(promotion.getEndDate()));
		default -> "";
		};
	}

	public static Notification buildDeliveryNotification(DeliverySchedule sched, PurchaseList purchaseList,
			Store store) {
		Notification notification = new Notification();
		LocalDateTime expiration = LocalDateTime.of(sched.getDate(), sched.getEndTime());
		notification.setExpiration(expiration);
		notification.setDeliverySchedule(sched);
		notification.setType(NotificationType.DELIVERY);
		notification.setUser(purchaseList.getUser());

		String message = String.format("%s of %s items scheduled at %s on %s from %s to %s", sched.getType(),
				getPurchaseListItemCountByStore(purchaseList, store), store.getName(), formatDateTime(sched.getDate()),
				formatDateTime(sched.getStartTime()), formatDateTime(sched.getEndTime()));
		notification.setMessage(message);

		return notification;
	}

	public static Notification buildPromotionNotification(Promotion promotion, InventoryItem inventoryItem, User user) {
		Notification notif = new Notification();
		notif.setExpiration(promotion.getEndDate());
		notif.setType(NotificationType.PROMOTION);
		notif.setUser(user);
		notif.setInventoryItem(inventoryItem);

		String message = getPromotionMessageTemplate(promotion, inventoryItem.getProduct().getName(),
				inventoryItem.getStore().getName());
		notif.setMessage(message);
		return notif;
	}

	public static String buildUpdateScheduleNotificationMessage(String type, LocalDate date, LocalTime start,
			LocalTime end, Integer count, String storeName) {
		return String.format("%s of %s items scheduled at %s on %s from %s to %s", type, count, storeName,
				formatDateTime(date), formatDateTime(start), formatDateTime(end));
	}

	public static String buildUpdatePromotionNotificationMessage(Promotion promotion, Notification notification) {
		return getPromotionMessageTemplate(promotion, notification.getInventoryItem().getProduct().getName(),
				notification.getInventoryItem().getStore().getName());
	}

	private static Integer getPurchaseListItemCountByStore(PurchaseList purchaseList, Store store) {
		return purchaseList.getPurchaseListItems().stream()
				.filter(pli -> pli.getInventoryItem().getStore().getName().equals(store.getName())).toList().size();
	}
}
