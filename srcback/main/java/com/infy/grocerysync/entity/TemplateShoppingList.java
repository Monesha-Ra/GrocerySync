package com.infy.grocerysync.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "template_shopping_list")
@Data
public class TemplateShoppingList {

   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Integer id;

   private String name;

   private String tag;
   
   @ManyToOne
   @JoinColumn(name = "user_id")
  
   private User user;

   @OneToMany(
           mappedBy = "templateShoppingList",
           fetch = FetchType.LAZY
   )
   private List<TemplateShoppingListItem> templateShoppingListItems;

   @CreationTimestamp
   private LocalDateTime createdAt;
}


