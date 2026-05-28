package com.infy.grocerysync.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.dto.TagDTO;
import com.infy.grocerysync.dto.UserDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.service.UserService;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {
		@Autowired
		private UserService userService;
		
		
		private static final String IS_USER = "hasRole('USER')";
		
		@GetMapping("/profile")
		@PreAuthorize(IS_USER)
		public ResponseEntity<UserDTO> getProfile(@AuthenticationPrincipal GSUserDetails user) throws GroceryException {
			UserDTO userdto=userService.getProfile(user.getId());
			if(userdto==null) {
				return ResponseEntity.noContent().build();
			}
			return new ResponseEntity<>(userdto,HttpStatus.OK);
		}
		@PostMapping("/addTag")
		@PreAuthorize(IS_USER)
		public ResponseEntity<TagDTO> addTag(@AuthenticationPrincipal GSUserDetails user,@RequestBody Map<String,String> tags) throws GroceryException {
			TagDTO tagdto=userService.addTag(user.getId(),tags.get("tagName"));
			if(tagdto==null) {
				return ResponseEntity.noContent().build();
			}
			return new ResponseEntity<>(tagdto,HttpStatus.CREATED);
		}
		@GetMapping("/tags")
		@PreAuthorize(IS_USER)
		public ResponseEntity<List<TagDTO>> getAllTags() throws GroceryException {
			List<TagDTO> tagdto=userService.getAllTags();
			if(tagdto==null) {
				return ResponseEntity.noContent().build();
			}
			return new ResponseEntity<List<TagDTO>>(tagdto,HttpStatus.OK);
		}
		
		
		
}
