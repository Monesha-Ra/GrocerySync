package com.infy.grocerysync.service;

import java.util.List;

import com.infy.grocerysync.dto.InventoryItemDTO;
import com.infy.grocerysync.dto.PromotionDTO;
import com.infy.grocerysync.dto.request.AnalyticsRequestDTO;
import com.infy.grocerysync.dto.request.PromotionUpdateRequestDTO;
import com.infy.grocerysync.dto.response.PromotionAnalyticsReportDTO;
import com.infy.grocerysync.exception.GroceryException;

public interface PromotionService {
	public PromotionDTO createPromotion(PromotionDTO promotion,Integer adminId) throws GroceryException;
	public List<PromotionDTO> getAllPromotions(Boolean active, Integer adminId) throws GroceryException;
	public void deletePromotion(Integer promotionId) throws GroceryException;
	public PromotionDTO updatePromotion(Integer promotionId,PromotionUpdateRequestDTO newPromotion) throws GroceryException;
	public PromotionAnalyticsReportDTO getPromotionAnalytics(AnalyticsRequestDTO analytics, Integer adminId) throws GroceryException;
}
