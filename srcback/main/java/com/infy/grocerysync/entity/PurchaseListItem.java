package com.infy.grocerysync.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "purchase_list_item")
public class PurchaseListItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "purchase_list_id")
    private PurchaseList purchaseList;

 
    @ManyToOne
    @JoinColumn(name = "inventory_item_id")
    private InventoryItem inventoryItem;

    private Double priceAtPurchase;
    
    @OneToOne
    @JoinColumn(name = "promotion_id")
    private Promotion appliedPromotion;
    private Integer quantity;
    
    @OneToOne
    @JoinColumn(name = "delivery_schedule_id")
    private DeliverySchedule deliverySchedule;

    
    @CreationTimestamp 
    private LocalDateTime createdAt;

}