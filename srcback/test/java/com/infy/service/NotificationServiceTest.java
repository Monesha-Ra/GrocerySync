package com.infy.service;

import com.infy.grocerysync.dto.NotificationDTO;
import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.model.NotificationType;
import com.infy.grocerysync.model.RecurringType;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.NotificationRepository;
import com.infy.grocerysync.service.NotificationServiceImpl;
import com.infy.grocerysync.entity.ShoppingList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

   @Mock
   private NotificationRepository notificationRepository;

   @InjectMocks
   private NotificationServiceImpl notificationService;

   private Notification notification;

   @BeforeEach
   void setUp() {
       notification = new Notification();
       notification.setId(1);
       notification.setMessage("Your order has been placed");
       notification.setType(NotificationType.DELIVERY);
       notification.setExpiration(LocalDateTime.now().plusDays(7));
       notification.setIsRead(false);
   }

   // -------------------------------------------------------------------------
   // getAllNotifications
   // -------------------------------------------------------------------------

   @Test
   void testGetAllNotifications_Valid() throws GroceryException {
       when(notificationRepository.getActiveNotifications(eq(1), any(LocalDateTime.class))).thenReturn(List.of(notification));

       List<NotificationDTO> result = notificationService.getAllNotifications(1);

       assertEquals(1, result.size());
       assertEquals(1, result.get(0).getId());
       assertEquals("Your order has been placed", result.get(0).getMessage());
       assertEquals(NotificationType.DELIVERY, result.get(0).getType());
       assertEquals(false, result.get(0).getIsRead());
   }

   @Test
   void testGetAllNotifications_Valid_ReturnsEmptyList() throws GroceryException {
       when(notificationRepository.getActiveNotifications(eq(99), any(LocalDateTime.class))).thenReturn(Collections.emptyList());

//       GroceryException ex = assertThrows(GroceryException.class, () -> notificationService.getAllNotifications(99));
//       
//       assertEquals("SERVICE.NOTIFICATION.NO_NOTIFICATIONS", ex.getMessage());
       List<?> result = notificationService.getAllNotifications(99);
       assertNotNull(result);
       assertTrue(result.isEmpty());
   }

   @Test
   void testGetAllNotifications_Valid_MultipleNotifications() throws GroceryException {
       Notification notification2 = new Notification();
       notification2.setId(2);
       notification2.setMessage("Your item is on sale");
       notification2.setType(NotificationType.PROMOTION);
       notification2.setExpiration(LocalDateTime.now().plusDays(3));
       notification2.setIsRead(false);

       when(notificationRepository.getActiveNotifications(eq(1), any(LocalDateTime.class))).thenReturn(List.of(notification, notification2));

       List<NotificationDTO> result = notificationService.getAllNotifications(1);

       assertEquals(2, result.size());
       assertEquals("Your order has been placed", result.get(0).getMessage());
       assertEquals("Your item is on sale", result.get(1).getMessage());
   }

   // -------------------------------------------------------------------------
   // deleteNotification
   // -------------------------------------------------------------------------

   @Test
   void testDeleteNotification_Valid() throws GroceryException {
       when(notificationRepository.existsById(1)).thenReturn(true);

       notificationService.deleteNotification(1);

       verify(notificationRepository).deleteById(1);
   }

   @Test
   void testDeleteNotification_InValid_NotFound() {
       when(notificationRepository.existsById(999)).thenReturn(false);

       GroceryException ex = assertThrows(GroceryException.class,
               () -> notificationService.deleteNotification(999));

       assertEquals("SERVICE.NOTIFICATION.NOTIFICATION_NOT_FOUND", ex.getMessage());
       verify(notificationRepository, never()).deleteById(any());
   }

   // -------------------------------------------------------------------------
   // readNotification
   // -------------------------------------------------------------------------

   @Test
   void testReadNotification_Valid() throws GroceryException {
       when(notificationRepository.findById(1)).thenReturn(Optional.of(notification));

       notificationService.readNotification(1);

       assertTrue(notification.getIsRead());
       verify(notificationRepository).findById(1);
   }

   @Test
   void testReadNotification_InValid_NotFound() {
       when(notificationRepository.findById(999)).thenReturn(Optional.empty());

       GroceryException ex = assertThrows(GroceryException.class,
               () -> notificationService.readNotification(999));

       assertEquals("SERVICE.NOTIFICATION.NOTIFICATION_NOT_FOUND", ex.getMessage());
   }
   
// -----------------------------------------------------------------------
// createRecurringNotifications
// -----------------------------------------------------------------------

@Test
void testCreateRecurringNotifications_NotRecurring() throws GroceryException {
   ShoppingList shoppingList = new ShoppingList();
   shoppingList.setIsRecurring(false);

   notificationService.createRecurringNotifications(shoppingList);

   verify(notificationRepository, never()).save(any());
}

@Test
void testCreateRecurringNotifications_Weekly() throws GroceryException {
   ShoppingList shoppingList = new ShoppingList();
   shoppingList.setIsRecurring(true);
   shoppingList.setRecurringFrequency(2);
   shoppingList.setRecurringType(RecurringType.WEEKLY);
   shoppingList.setName("Weekly List");

   notificationService.createRecurringNotifications(shoppingList);

   verify(notificationRepository, times(2)).save(any(Notification.class));
}
// BI-WEEKLY-> exactly 2 notifications are created and saved —
// one per week going forward.

@Test
void testCreateRecurringNotifications_Biweekly() throws GroceryException {
   ShoppingList shoppingList = new ShoppingList();
   shoppingList.setIsRecurring(true);
   shoppingList.setRecurringFrequency(2);
   shoppingList.setRecurringType(RecurringType.BIWEEKLY);
   shoppingList.setName("Biweekly List");

   notificationService.createRecurringNotifications(shoppingList);

   verify(notificationRepository, times(2)).save(any(Notification.class));
}

@Test
void testCreateRecurringNotifications_Monthly() throws GroceryException {
   ShoppingList shoppingList = new ShoppingList();
   shoppingList.setIsRecurring(true);
   shoppingList.setRecurringFrequency(3);
   shoppingList.setRecurringType(RecurringType.MONTHLY);
   shoppingList.setName("Monthly List");

   notificationService.createRecurringNotifications(shoppingList);

   verify(notificationRepository, times(3)).save(any(Notification.class));
}

@Test
void testCreateRecurringNotifications_CorrectMessage() throws GroceryException {
   ShoppingList shoppingList = new ShoppingList();
   shoppingList.setIsRecurring(true);
   shoppingList.setRecurringFrequency(1);
   shoppingList.setRecurringType(RecurringType.WEEKLY);
   shoppingList.setName("Test List");

   notificationService.createRecurringNotifications(shoppingList);

   ArgumentCaptor<Notification> captor =
       ArgumentCaptor.forClass(Notification.class);
   verify(notificationRepository).save(captor.capture());

   Notification saved = captor.getValue();
   assertEquals(
       "Your shopping list \"Test List\" is due for purchase in two days.",
       saved.getMessage()
   );
   assertEquals(NotificationType.RECURRING_LIST, saved.getType());
   assertNotNull(saved.getExpiration());
}
}
 