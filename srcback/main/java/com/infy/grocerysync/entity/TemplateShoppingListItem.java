package com.infy.grocerysync.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "template_shopping_list_item")
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
public class TemplateShoppingListItem {

   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Integer id;

   @OneToOne
   @JoinColumn(name = "product_id")
   private Product product;

   private Integer quantity;

   private Double notificationThreshold;

   @ManyToOne
   @JoinColumn(name = "template_shopping_list_id")
   @JsonIgnore
   private TemplateShoppingList templateShoppingList;

   @CreationTimestamp
   private LocalDateTime createdAt;
}


