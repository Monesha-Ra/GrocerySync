package com.infy.grocerysync.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.infy.grocerysync.dto.InventoryChangeLogDTO;
import com.infy.grocerysync.dto.InventoryItemDTO;
import com.infy.grocerysync.dto.PromotionDTO;
import com.infy.grocerysync.dto.request.AnalyticsRequestDTO;
import com.infy.grocerysync.dto.request.PriceComparisonRequestDTO;
import com.infy.grocerysync.dto.request.StockUpdateDTO;
import com.infy.grocerysync.dto.response.ProductAnalyticsReportDTO;
import com.infy.grocerysync.dto.response.ProductForUpdateDTO;
import com.infy.grocerysync.dto.response.ProductPriceComparisonDTO;
import com.infy.grocerysync.dto.response.StockUpdateReportDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.service.InventoryService;
import com.infy.grocerysync.service.PriceComparisonService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

	private static final String IS_ADMIN = "hasRole('ADMIN')";

	@Autowired
	private InventoryService inventoryService;

	@Autowired
	private PriceComparisonService priceComparisonService;

	@PutMapping("/bulk")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<List<StockUpdateReportDTO>> bulkUpdateInventory(@RequestParam("file") MultipartFile file,
			@AuthenticationPrincipal GSUserDetails user) throws GroceryException {
		List<StockUpdateReportDTO> result = inventoryService.updateStockInBulk(file, user.getId());
		return new ResponseEntity<>(result, HttpStatus.OK);
	}

	@PutMapping("/individual")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<Boolean> individualUpdateInventory(@RequestBody @Valid StockUpdateDTO stockUpdate,
			@AuthenticationPrincipal GSUserDetails user) throws GroceryException {
		Boolean result = inventoryService.updateStockIndividual(stockUpdate, user.getId());

		return new ResponseEntity<>(result, HttpStatus.OK);

	}

	@GetMapping("/log")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<List<InventoryChangeLogDTO>> getInventoryChangeLog(
			@AuthenticationPrincipal GSUserDetails user) throws GroceryException {
		List<InventoryChangeLogDTO> result = inventoryService.getInventoryChangeLog(user.getId());

		return new ResponseEntity<>(result, HttpStatus.OK);
	}

	@GetMapping("/products/{productId}")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<ProductForUpdateDTO> getProductDetailsForUpdate(@AuthenticationPrincipal GSUserDetails user,
			@PathVariable("productId") Integer productId) throws GroceryException {
		ProductForUpdateDTO product = inventoryService.getProductForUpdate(productId, user.getId());

		return new ResponseEntity<>(product, HttpStatus.OK);
	}

	@PostMapping("/pricecomp")
	public ResponseEntity<List<ProductPriceComparisonDTO>> comparePrices(@RequestBody PriceComparisonRequestDTO req)
			throws GroceryException {

		List<ProductPriceComparisonDTO> response = priceComparisonService.comparePrices(req);

		return new ResponseEntity<>(response, HttpStatus.OK);
	}

//	/inventory - all inventory items
//	/inventory?promotion=true/false - filter by promotion status
//	/inventory?promotionId=<id> - filter by promotion id
	@GetMapping
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<List<InventoryItemDTO>> getMyInventoryItems(@AuthenticationPrincipal GSUserDetails user,
			@RequestParam(required = false) Boolean promotion, @RequestParam(required = false) Integer promotionId)
			throws GroceryException {
		List<InventoryItemDTO> res = inventoryService.getInventoryItems(promotionId, user.getId());

		return new ResponseEntity<>(res, HttpStatus.OK);
	}

	@PatchMapping("/{inventoryId}/promotion/{promotionId}")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<PromotionDTO> applyPromotion(@PathVariable Integer inventoryId,
			@PathVariable Integer promotionId) throws GroceryException {
		PromotionDTO promotion = inventoryService.applyPromotion(inventoryId, promotionId);
		return new ResponseEntity<>(promotion, HttpStatus.OK);
	}

	@DeleteMapping("/{inventoryId}/promotion")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<Void> removePromotion(@PathVariable Integer inventoryId) throws GroceryException {
		inventoryService.removePromotion(inventoryId);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/analytics")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<ProductAnalyticsReportDTO> getProductAnalytics(@RequestBody AnalyticsRequestDTO analytics,
			@AuthenticationPrincipal GSUserDetails user) throws GroceryException {
		if (analytics.getStartDate() == null || analytics.getEndDate() == null)
			throw new GroceryException("VALIDATION.ANALYTICS_DATE", HttpStatus.BAD_REQUEST);

		ProductAnalyticsReportDTO result = inventoryService.getInventoryAnalytics(user.getId(), analytics);
		return new ResponseEntity<>(result, HttpStatus.OK);
	}

	@PostMapping("/analytics/export")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<byte[]> exportAnalyticsData(@RequestBody AnalyticsRequestDTO analytics,
			@AuthenticationPrincipal GSUserDetails user) throws GroceryException {
		byte[] file = inventoryService.exportAnalyticsData(user.getId(), analytics);
		return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=analytics-report.xlsx")
				.contentType(
						MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
				.body(file);
	}
}
