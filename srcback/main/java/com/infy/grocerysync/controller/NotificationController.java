package com.infy.grocerysync.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.dto.NotificationDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.service.NotificationService;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

	
	@Autowired
	private NotificationService notificationService;
	
	private final static String IS_USER = "hasRole('USER')";

	
	@GetMapping
	@PreAuthorize(IS_USER)
	public ResponseEntity<List<NotificationDTO>> getAllNotifications(@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
		List<NotificationDTO> res = notificationService.getAllNotifications(user.getId());
		
		return new ResponseEntity<>(res,HttpStatus.OK);
	}
	
	@PatchMapping("/{notificationId}")
	@PreAuthorize(IS_USER)
	public ResponseEntity<String> readNotification(@PathVariable Integer notificationId) throws GroceryException{
		notificationService.readNotification(notificationId);
		
		return new ResponseEntity<>("Notification marked as read successfully", HttpStatus.OK);
	}
	
	@DeleteMapping("/{id}")
	@PreAuthorize(IS_USER)
	public ResponseEntity<String> deleteNotification(@PathVariable Integer id) throws GroceryException{
		notificationService.deleteNotification(id);
		return new ResponseEntity<>("Deleted successfully", HttpStatus.OK);
	}
}
