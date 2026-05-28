package com.infy.grocerysync.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.PromotionDTO;
import com.infy.grocerysync.dto.StorePriceDTO;
import com.infy.grocerysync.dto.request.PriceComparisonRequestDTO;
import com.infy.grocerysync.dto.response.ProductPriceComparisonDTO;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.InventoryItemRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PriceComparisonServiceImpl implements PriceComparisonService {
   private final InventoryItemRepository inventoryRepository;
   private ModelMapper modelMapper = new ModelMapper();

   @Override
   public List<ProductPriceComparisonDTO> comparePrices(
           PriceComparisonRequestDTO request) throws GroceryException {
       
       if (request.getProductIds() == null || request.getProductIds().isEmpty()) {
           throw new GroceryException("Product IDs cannot be empty");
       }
       
       if (request.getStoreIds() == null || request.getStoreIds().isEmpty()) {
           throw new GroceryException("Store IDs cannot be empty");
       }

       List<InventoryItem> inventories = inventoryRepository
               .findByProductIdInAndStoreIdIn(
                       request.getProductIds(),
                       request.getStoreIds()
               );

       Map<Integer, List<InventoryItem>> groupedByProduct = inventories.stream()
               .collect(Collectors.groupingBy(
                       inv -> inv.getProduct().getId()
               ));

       List<ProductPriceComparisonDTO> response = new ArrayList<>();
       
       for (Map.Entry<Integer, List<InventoryItem>> entry : groupedByProduct.entrySet()) {
           List<InventoryItem> productInventories = entry.getValue();
           InventoryItem first = productInventories.get(0);
           
           List<StorePriceDTO> storePrices = productInventories.stream()
                   .map(inv -> {
                  
                       PromotionDTO promoDto = null;
                       if (inv.getPromotion() != null) {
                           promoDto = modelMapper.map(inv.getPromotion(), PromotionDTO.class);
                       }

                       return StorePriceDTO.builder()
                               .storeId(inv.getStore().getId())
                               .storeName(inv.getStore().getName())
                               .price(inv.getPrice())
                               .stockQuantity(inv.getStock())
                               .lastUpdated(inv.getUpdatedAt())
                               .promotion(promoDto) // Field added here
                               .build();
                   })
                   .toList();

           ProductPriceComparisonDTO dto = ProductPriceComparisonDTO.builder()
                   .productId(first.getProduct().getId())
                   .productName(first.getProduct().getName())
                   .prices(storePrices)
                   .build();
           
           response.add(dto);
       }
       
       return response;
   }
}