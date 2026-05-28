package com.infy.grocerysync.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.infy.grocerysync.model.RecurringType;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "shopping_list")
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
public class ShoppingList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String tag;

    @ManyToOne
    @JoinColumn(name = "user_id")
   
    private User user;

    @OneToMany(
            mappedBy = "shoppingList",
            fetch = FetchType.LAZY
        )
        private List<ShoppingListItem> shoppingListItems;
    @OneToMany(mappedBy="shoppingList")
    @JsonIgnore
	private List<ShoppingListSharing> shoppingListSharing;
    
    private Boolean isRecurring;

    @Enumerated(EnumType.STRING)
    private RecurringType recurringType;

    private Integer recurringFrequency;

    private LocalDateTime nextNotificationDate;
    @CreationTimestamp 
    private LocalDateTime createdAt;
    
   




   
}