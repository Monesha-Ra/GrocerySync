package com.infy.grocerysync.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.infy.grocerysync.dto.InventoryChangeLogDTO;
import com.infy.grocerysync.dto.InventoryItemDTO;
import com.infy.grocerysync.dto.ProductDTO;
import com.infy.grocerysync.dto.PromotionDTO;
import com.infy.grocerysync.dto.request.AnalyticsRequestDTO;
import com.infy.grocerysync.dto.request.StockUpdateDTO;
import com.infy.grocerysync.dto.response.ProductAnalyticsReportDTO;
import com.infy.grocerysync.dto.response.ProductForUpdateDTO;
import com.infy.grocerysync.dto.response.StockUpdateReportDTO;
import com.infy.grocerysync.exception.GroceryException;

public interface InventoryService {
	
	public List<InventoryItemDTO> getPromotedInventoryItems();
	public List<StockUpdateReportDTO> updateStockInBulk(MultipartFile file, Integer adminId)
			throws GroceryException;
	
	public Boolean updateStockIndividual(StockUpdateDTO stockUpdate, Integer adminId)
			throws GroceryException;
	
	public List<InventoryChangeLogDTO> getInventoryChangeLog(Integer adminId) throws GroceryException;
	
	public ProductForUpdateDTO getProductForUpdate(Integer productId,Integer adminId) throws GroceryException; 
	
	public List<InventoryItemDTO> getInventoryItems(Integer promotionId, Integer adminId) throws GroceryException;
	
	public PromotionDTO applyPromotion(Integer inventoryId,Integer promotionId) throws GroceryException;
	
	public void removePromotion(Integer inventoryId) throws GroceryException;
	

	public List<InventoryItemDTO> getEcoFriendlyAlternatives(Integer inventoryId) throws GroceryException;
	public List<InventoryItemDTO> getItemsBySustainability(Integer minScore) throws GroceryException;
	
	public ProductAnalyticsReportDTO getInventoryAnalytics(Integer storeId,AnalyticsRequestDTO analytics) throws GroceryException;
	
	public byte[] exportAnalyticsData(Integer storeId,AnalyticsRequestDTO analytics) throws GroceryException;
}
