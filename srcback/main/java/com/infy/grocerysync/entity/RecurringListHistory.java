package com.infy.grocerysync.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class RecurringListHistory {

   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Integer id;

   @ManyToOne
   @JoinColumn(name = "shopping_list_id")
   private ShoppingList shoppingList;

   private String recurringTypeOld;

   private String recurringTypeNew;

   private Integer recurringCountOld;

   private Integer recurringCountNew;

   private Boolean isRecurringOld;

   private Boolean isRecurringNew;

   private LocalDateTime modifiedAt = LocalDateTime.now();
}