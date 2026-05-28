package com.infy.grocerysync.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.model.NotificationType;
import com.infy.grocerysync.model.RecurringType;
import com.infy.grocerysync.repository.NotificationRepository;
import com.infy.grocerysync.repository.ShoppingListRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class RecurringListServiceImpl implements RecurringListService {

   @Autowired
   private ShoppingListRepository shoppingListRepository;

   @Autowired
   private NotificationRepository notificationRepository;

   @Scheduled(cron = "0 0 * * * *")
   public void processRecurringLists() {

       List<ShoppingList> recurringLists =
               shoppingListRepository.findRecurringListsToNotify(
                       LocalDateTime.now()
               );

       for (ShoppingList list : recurringLists) {

           Notification notification = new Notification();

           notification.setUser(list.getUser());

           notification.setType(NotificationType.RECURRING_LIST);

           notification.setMessage(
                   "Your recurring shopping list '"
                           + list.getName()
                           + "' is ready again."
           );

           notification.setExpiration(
                   LocalDateTime.now().plusDays(7)
           );


           notification.setIsRead(false);

           notificationRepository.save(notification);

           updateNextNotification(list);
       }
   }

   public void updateNextNotification(ShoppingList list) {

       if (list.getRecurringType() == RecurringType.WEEKLY) {

           list.setNextNotificationDate(
                   list.getNextNotificationDate().plusWeeks(1)
           );

       } else if (list.getRecurringType() == RecurringType.BIWEEKLY) {

           list.setNextNotificationDate(
                   list.getNextNotificationDate().plusWeeks(2)
           );

       } else if (list.getRecurringType() == RecurringType.MONTHLY) {

           list.setNextNotificationDate(
                   list.getNextNotificationDate().plusMonths(1)
           );
       }

       list.setRecurringFrequency(
               list.getRecurringFrequency() - 1
       );

       if (list.getRecurringFrequency() <= 0) {

           list.setIsRecurring(false);

           list.setRecurringType(null);

           list.setNextNotificationDate(null);
       }

       shoppingListRepository.save(list);
   }
}