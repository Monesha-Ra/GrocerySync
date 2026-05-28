package com.infy.grocerysync.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.dto.PurchaseListDTO;
import com.infy.grocerysync.dto.PurchaseListItemRequestDTO;
import com.infy.grocerysync.dto.request.PriceTrendRequestDTO;
import com.infy.grocerysync.dto.response.PriceTrendResponseDTO;
import com.infy.grocerysync.dto.response.PurchaseHistoryDTO;
import com.infy.grocerysync.dto.SpendingHistoryDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.service.PriceTrendService;
import com.infy.grocerysync.service.PurchaseListService;

@RestController
@RequestMapping("/purchaselists")
public class PurchaseListController {

	@Autowired
	private PurchaseListService purchaseListService;
//	@Autowired
//	private UserRepository userRepository;
	
	@Autowired
	private PriceTrendService priceTrendService;

	@GetMapping("/{purchaseListId}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<PurchaseListDTO> getPurchaseList(@PathVariable Integer purchaseListId)
			throws GroceryException {
		PurchaseListDTO result = purchaseListService.getPurchaseList(purchaseListId);

		return new ResponseEntity<>(result, HttpStatus.OK);
	}

	@GetMapping("/purchasehistory")
	@PreAuthorize("hasRole('USER')")
    public ResponseEntity<PurchaseHistoryDTO> getPurchaseHistory(@AuthenticationPrincipal GSUserDetails user)
                                 throws GroceryException {
                   PurchaseHistoryDTO result = purchaseListService.getAllPurchaseListByUser(user.getId());
                   return new ResponseEntity<>(result, HttpStatus.OK);
    }

	
	@PostMapping("")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<PurchaseListDTO> checkout(
			@RequestBody List<PurchaseListItemRequestDTO> itemRequests,
			Authentication authentication)
			throws GroceryException{
		GSUserDetails user = (GSUserDetails) authentication.getPrincipal();
		PurchaseListDTO result = purchaseListService.createPurchaseList( itemRequests, user.getId());

		return new ResponseEntity<>(result, HttpStatus.CREATED);
	}
	

	@PostMapping("/trend")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<List<PriceTrendResponseDTO>> getTrend(@RequestBody PriceTrendRequestDTO request){
		try {
			List <PriceTrendResponseDTO> trendData =priceTrendService.getPriceTrend(request);
			return ResponseEntity.ok(trendData);
		}
		catch(Exception e) {
			return ResponseEntity.badRequest().build();
		}
	}
	@GetMapping("/spendinghistory")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<List<SpendingHistoryDTO>> getSpendingHistory(
	       @RequestParam String startDate,
	       @RequestParam String endDate,
	       Authentication authentication) throws GroceryException {

	   GSUserDetails user = (GSUserDetails) authentication.getPrincipal();
	   LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
	   LocalDateTime end = LocalDate.parse(endDate).atTime(23, 59, 59);

	   List<SpendingHistoryDTO> result = purchaseListService
	       .getSpendingHistory(user.getId(), start, end);

	   return new ResponseEntity<>(result, HttpStatus.OK);
	}
}
