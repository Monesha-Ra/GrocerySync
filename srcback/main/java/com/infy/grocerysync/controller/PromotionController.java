package com.infy.grocerysync.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.dto.InventoryItemDTO;
import com.infy.grocerysync.dto.PromotionDTO;
import com.infy.grocerysync.dto.request.AnalyticsRequestDTO;
import com.infy.grocerysync.dto.request.PromotionUpdateRequestDTO;
import com.infy.grocerysync.dto.response.PromotionAnalyticsReportDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.service.GSUserDetailsService;
import com.infy.grocerysync.service.PromotionService;

@RestController
@RequestMapping("/promotions")
public class PromotionController {
	private static final String IS_ADMIN = "hasRole('ADMIN')";

	@Autowired
	private PromotionService promotionService;

	@PostMapping("")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<PromotionDTO> createPromotion(@RequestBody PromotionDTO promotion,
			@AuthenticationPrincipal GSUserDetails user) throws GroceryException {
		PromotionDTO res = promotionService.createPromotion(promotion, user.getId());

		return new ResponseEntity<>(res, HttpStatus.OK);
	}

	@GetMapping
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<List<PromotionDTO>> getAllPromotions(@RequestParam(required = false) Boolean active,
			@AuthenticationPrincipal GSUserDetails user) throws GroceryException {
		List<PromotionDTO> res = promotionService.getAllPromotions(active, user.getId());

		return new ResponseEntity<>(res, HttpStatus.OK);
	}

	@DeleteMapping("/{promotionId}")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<Void> deletePromotion(@PathVariable Integer promotionId) throws GroceryException {
		promotionService.deletePromotion(promotionId);
		return ResponseEntity.noContent().build();
	}

	@PutMapping("/{promotionId}")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<PromotionDTO> updatePromotion(@RequestBody PromotionUpdateRequestDTO newPromotion,
			@PathVariable Integer promotionId) throws GroceryException {
		PromotionDTO res = promotionService.updatePromotion(promotionId, newPromotion);

		return new ResponseEntity<>(res, HttpStatus.OK);
	}

	@PostMapping("/analytics")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<PromotionAnalyticsReportDTO> getPromotionAnalytics(
			@AuthenticationPrincipal GSUserDetailsService user,@RequestBody AnalyticsRequestDTO analytics) throws GroceryException {
		PromotionAnalyticsReportDTO report = promotionService.getPromotionAnalytics(analytics,0);
		return new ResponseEntity<>(report,HttpStatus.OK);
	}

}
