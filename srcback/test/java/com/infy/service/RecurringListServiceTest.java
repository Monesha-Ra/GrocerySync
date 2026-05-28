package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.model.RecurringType;
import com.infy.grocerysync.repository.NotificationRepository;
import com.infy.grocerysync.repository.ShoppingListRepository;
import com.infy.grocerysync.service.RecurringListServiceImpl;

@ExtendWith(MockitoExtension.class)
class RecurringListServiceTest {

   @InjectMocks
   private RecurringListServiceImpl service;

   @Mock
   private ShoppingListRepository shoppingListRepository;

   @Mock
   private NotificationRepository notificationRepository;

   @Test
   void processRecurringLists_success() {

       User user = new User();
       user.setId(1);

       ShoppingList list = new ShoppingList();

       list.setId(1);
       list.setName("Monthly Grocery");

       list.setUser(user);

       list.setIsRecurring(true);

       list.setRecurringType(RecurringType.WEEKLY);

       list.setRecurringFrequency(5);

       list.setNextNotificationDate(
               LocalDateTime.now().minusHours(1)
       );

       when(shoppingListRepository
               .findRecurringListsToNotify(any()))
               .thenReturn(List.of(list));

       service.processRecurringLists();

       verify(notificationRepository)
               .save(any(Notification.class));

       verify(shoppingListRepository)
               .save(list);

       assertEquals(4, list.getRecurringFrequency());
   }

   @Test
   void processRecurringLists_emptyList() {

       when(shoppingListRepository
               .findRecurringListsToNotify(any()))
               .thenReturn(List.of());

       service.processRecurringLists();

       assertTrue(true);
   }

   @Test
   void processRecurringLists_repositoryException() {

       when(shoppingListRepository
               .findRecurringListsToNotify(any()))
               .thenThrow(new RuntimeException("DB Error"));

       Exception ex = assertThrows(
               RuntimeException.class,
               () -> service.processRecurringLists()
       );

       assertEquals("DB Error", ex.getMessage());
   }

   @Test
   void processRecurringLists_notificationSaveException() {

       User user = new User();
       user.setId(1);

       ShoppingList list = new ShoppingList();

       list.setUser(user);

       list.setName("Weekly");

       list.setRecurringType(RecurringType.WEEKLY);

       list.setRecurringFrequency(2);

       list.setNextNotificationDate(
               LocalDateTime.now().minusMinutes(1)
       );

       when(shoppingListRepository
               .findRecurringListsToNotify(any()))
               .thenReturn(List.of(list));

       when(notificationRepository.save(any(Notification.class)))
               .thenThrow(new RuntimeException("Save failed"));

       Exception ex = assertThrows(
               RuntimeException.class,
               () -> service.processRecurringLists()
       );

       assertEquals("Save failed", ex.getMessage());
   }

   @Test
   void updateNextNotification_weeklySuccess() {

       ShoppingList list = new ShoppingList();

       list.setRecurringType(RecurringType.WEEKLY);

       list.setRecurringFrequency(5);

       LocalDateTime current =
               LocalDateTime.now();

       list.setNextNotificationDate(current);

       service.updateNextNotification(list);

       assertEquals(4, list.getRecurringFrequency());

       assertEquals(
               current.plusWeeks(1),
               list.getNextNotificationDate()
       );
   }

   @Test
   void updateNextNotification_biweeklySuccess() {

       ShoppingList list = new ShoppingList();

       list.setRecurringType(RecurringType.BIWEEKLY);

       list.setRecurringFrequency(4);

       LocalDateTime current =
               LocalDateTime.now();

       list.setNextNotificationDate(current);

       service.updateNextNotification(list);

       assertEquals(
               current.plusWeeks(2),
               list.getNextNotificationDate()
       );

       assertEquals(3, list.getRecurringFrequency());
   }

   @Test
   void updateNextNotification_monthlySuccess() {

       ShoppingList list = new ShoppingList();

       list.setRecurringType(RecurringType.MONTHLY);

       list.setRecurringFrequency(3);

       LocalDateTime current =
               LocalDateTime.now();

       list.setNextNotificationDate(current);

       service.updateNextNotification(list);

       assertEquals(
               current.plusMonths(1),
               list.getNextNotificationDate()
       );

       assertEquals(2, list.getRecurringFrequency());
   }

   @Test
   void updateNextNotification_disableRecurring() {

       ShoppingList list = new ShoppingList();

       list.setRecurringType(RecurringType.WEEKLY);

       list.setRecurringFrequency(1);

       list.setIsRecurring(true);

       list.setNextNotificationDate(
               LocalDateTime.now()
       );

       service.updateNextNotification(list);

       assertFalse(list.getIsRecurring());

       assertNull(list.getRecurringType());

       assertNull(list.getNextNotificationDate());

       assertEquals(0, list.getRecurringFrequency());
   }

   @Test
   void updateNextNotification_nullDate() {

       ShoppingList list = new ShoppingList();

       list.setRecurringType(RecurringType.WEEKLY);

       list.setRecurringFrequency(5);

       list.setNextNotificationDate(null);

       assertThrows(
               NullPointerException.class,
               () -> service.updateNextNotification(list)
       );
   }

   @Test
   void updateNextNotification_saveException() {

       ShoppingList list = new ShoppingList();

       list.setRecurringType(RecurringType.WEEKLY);

       list.setRecurringFrequency(5);

       list.setNextNotificationDate(
               LocalDateTime.now()
       );

       when(shoppingListRepository.save(any()))
               .thenThrow(new RuntimeException("Save Error"));

       Exception ex = assertThrows(
               RuntimeException.class,
               () -> service.updateNextNotification(list)
       );

       assertEquals("Save Error", ex.getMessage());
   }
}