package com.infy.grocerysync.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HomeResponseDTO {
    private List<ProductDTO> products;
    private List<InventoryItemDTO> inventoryItems;
}
