package com.infy.grocerysync.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.service.annotation.DeleteExchange;

import com.infy.grocerysync.dto.DeliveryScheduleDTO;
import com.infy.grocerysync.dto.request.ScheduleDeliveryDTO;
import com.infy.grocerysync.dto.response.AvailableSlotsDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.service.DeliveryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/delivery")
@Validated
public class DeliveryController {

	
	private static final String IS_USER = "hasRole('USER')";
	private static final String IS_ADMIN = "hasRole('ADMIN')";
	private static final String IS_USER_OR_ADMIN = "hasAnyRole('USER','ADMIN')";

	@Autowired
	private DeliveryService deliveryService;


	@GetMapping("/slots/{purchaseListId}")
	public ResponseEntity<List<AvailableSlotsDTO>> getAllDeliverySlots(@PathVariable Integer purchaseListId)
			throws GroceryException {
		List<AvailableSlotsDTO> res = deliveryService.getAllDeliverySlots(purchaseListId);
		return new ResponseEntity<>(res, HttpStatus.OK);
	}

	@PostMapping("")
	public ResponseEntity<List<DeliveryScheduleDTO>> scheduleDelivery(
			@RequestBody @Valid List<ScheduleDeliveryDTO> schedule) throws GroceryException {
		List<DeliveryScheduleDTO> result = deliveryService.scheduleNewDelivery(schedule);
		return new ResponseEntity<>(result, HttpStatus.OK);
	}
	
	@GetMapping("/my")
	@PreAuthorize(IS_USER_OR_ADMIN)
	public ResponseEntity<List<DeliveryScheduleDTO>> getUserDeliverySchedules(@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
		List<DeliveryScheduleDTO> result = deliveryService.getAllSchedules(user.getId(),user.getRole());
		return new ResponseEntity<>(result,HttpStatus.OK);
	}
	
	@PutMapping("/{deliveryScheduleId}")
	@PreAuthorize(IS_USER)
	public ResponseEntity<DeliveryScheduleDTO> updateDeliverySchedule(@PathVariable Integer deliveryScheduleId, @RequestBody DeliveryScheduleDTO schedule) throws GroceryException{
		DeliveryScheduleDTO result = deliveryService.updateSchedule(deliveryScheduleId, schedule);
		
		return new ResponseEntity<>(result,HttpStatus.OK);
	}
	
	@PatchMapping("/{deliveryScheduleId}")
	@PreAuthorize(IS_ADMIN)
	public ResponseEntity<Void> completeDelivery(@PathVariable Integer deliveryScheduleId) throws GroceryException{
		deliveryService.completeDelivery(deliveryScheduleId);
		
		return ResponseEntity.noContent().build();
	}
	
	@DeleteMapping("/{deliveryScheduleId}")
	@PreAuthorize(IS_USER_OR_ADMIN)
	public ResponseEntity<Void> deleteDeliverySchedule(@PathVariable Integer deliveryScheduleId) throws GroceryException{
		deliveryService.deleteSchedule(deliveryScheduleId);
		
		return ResponseEntity.noContent().build();
	}

}
