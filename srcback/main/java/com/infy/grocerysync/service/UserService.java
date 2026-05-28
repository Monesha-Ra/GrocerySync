package com.infy.grocerysync.service;

import java.util.List;

import com.infy.grocerysync.dto.TagDTO;
import com.infy.grocerysync.dto.UserDTO;
import com.infy.grocerysync.exception.GroceryException;

public interface UserService {
		public UserDTO getProfile(Integer id) throws GroceryException;
		public TagDTO addTag(Integer id,String name) throws GroceryException;
		public List<TagDTO> getAllTags();
}
