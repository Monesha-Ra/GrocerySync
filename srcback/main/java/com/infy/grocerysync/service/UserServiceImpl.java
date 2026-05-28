package com.infy.grocerysync.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.TagDTO;
import com.infy.grocerysync.dto.UserDTO;
import com.infy.grocerysync.entity.Tag;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.TagRepository;
import com.infy.grocerysync.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

	@Autowired 
	private UserRepository userRepo;
	@Autowired 
	private TagRepository tagRepo;
	private ModelMapper map=new ModelMapper();
	public UserDTO getProfile(Integer id) throws GroceryException {
		User user=userRepo.findById(id).orElseThrow(()->new GroceryException("SERVICE.USER.NOT_FOUND",HttpStatus.NOT_FOUND));
		
		UserDTO userdto=map.map(user, UserDTO.class);
		List<TagDTO> tags=user.getTags().stream().map(tag->{
			TagDTO t=new TagDTO();
			t.setId(tag.getId());
			t.setName(tag.getName());
			t.setCreatedAt(tag.getCreatedAt());
			return t;
		}).collect(Collectors.toList());
		userdto.setTags(tags);
		
		return userdto;
	}
	
	
	public TagDTO addTag(Integer userId,String tagName) throws GroceryException {
		User user=userRepo.findById(userId).orElseThrow(()->new GroceryException("SERVICE.USER.NOT_FOUND",HttpStatus.NOT_FOUND));
		//TagDTO saved=new TagDTO();
		
		Tag tag=tagRepo.findByNameIgnoreCase(tagName.trim()).orElseGet(()->{
			Tag t=new Tag();
			t.setName(tagName);
			
			 return tagRepo.save(t);
			
		});
		
		
		if (user.getTags().isEmpty()) {
			user.setTags(new ArrayList<>());
		}
		List<Tag> temp=user.getTags();
		
		if (!user.getTags().contains(tag)) {
			temp.add(tag);
			user.setTags(temp);
		}
		userRepo.save(user); 
		return map.map(tag, TagDTO.class);
	}
	public List<TagDTO> getAllTags(){
		List<TagDTO> tags=((Collection<Tag>) tagRepo.findAll()).stream().map(
				t->{
					return map.map(t,TagDTO.class);
				}
				).toList();
		
		
		return tags;
	}
	
	
}
