package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class StorePriceDTO {

    private Integer storeId;
    private String storeName;
    private Integer price;
    private Integer stockQuantity;
    private LocalDateTime lastUpdated;
    private PromotionDTO promotion;
}