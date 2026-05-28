package com.infy.grocerysync.repository;

import java.awt.print.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.Notification;

import jakarta.transaction.Transactional;

@Repository
public interface NotificationRepository extends CrudRepository<Notification, Integer> {
	@Modifying
	public void deleteAllByInventoryItemId(Integer inventoryId);

	@Modifying
	public void deleteAllByDeliveryScheduleId(Integer deliveryScheduleId);

	@Modifying
	@Query("DELETE FROM Notification n WHERE n.inventoryItem.id IN :inventoryItemIds")
	public void deleteNotificationsByInventoryItemIds(List<Integer> inventoryItemIds);

	@Query("""
			SELECT n FROM Notification n
			WHERE (n.user.id = :userId AND CURRENT_TIMESTAMP < n.expiration) AND
			((n.type = 'PROMOTION' AND n.inventoryItem IS NOT NULL) OR (n.type = 'DELIVERY' AND n.deliverySchedule IS NOT NULL)
			OR (n.type = 'RECURRING_LIST' AND n.expiration <= :twoDaysLater
			)
			)
			ORDER BY n.expiration
			""")

	public List<Notification> getActiveNotifications(Integer userId, LocalDateTime twoDaysLater);

	public Optional<Notification> findByDeliveryScheduleId(Integer deliveryScheduleId);

	public Optional<Notification> findByInventoryItemId(Integer inventoryItemId);

	@Query("""
			SELECT n FROM Notification n
			INNER JOIN InventoryItem ii ON n.inventoryItem.id=ii.id
			INNER JOIN Promotion p ON p.id=ii.promotion.id
			WHERE ii.promotion IS NOT NULL
			""")
	public List<Notification> getPromotionNotifications(Integer promotionId);

	@Transactional
	@Modifying
	void deleteByShoppingListId(Integer listId);

	@Query("""
			SELECT n FROM Notification n
			WHERE n.user.id = :userId AND n.isRead = false AND
			n.expiration BETWEEN CURRENT_TIMESTAMP AND :futureDate
			ORDER BY n.expiration DESC
			""")
	public List<Notification> getUpcomingNotifications(Integer userId, LocalDateTime futureDate);

	public List<Notification> findByShoppingListId(Integer listId);

	@Modifying
	@Query("""
			DELETE FROM Notification n
			WHERE n.inventoryItem.promotion IS NOT NULL
			AND n.inventoryItem.promotion.id = :promotionId
			""")
	public int deletePromotionNotifications(Integer promotionId);
}
