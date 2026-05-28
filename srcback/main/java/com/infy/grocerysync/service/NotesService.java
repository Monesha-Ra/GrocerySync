package com.infy.grocerysync.service;

import java.util.List;

import org.springframework.web.bind.annotation.RequestBody;

import com.infy.grocerysync.dto.NotesDTO;
import com.infy.grocerysync.dto.request.AddNotesRequestDTO;
import com.infy.grocerysync.entity.ShoppingListItem;
import com.infy.grocerysync.exception.GroceryException;

public interface NotesService {

	
	public NotesDTO addNote(AddNotesRequestDTO notes,Integer userId) throws GroceryException;
	
	public List<NotesDTO> getNotesByShoppingListItem(Integer shoppingListItemId,Integer userId) throws GroceryException;
	
	public boolean deleteNoteByUserId(Integer noteId,Integer userId) throws GroceryException;
	
	public NotesDTO editNote(Integer noteId,String note,Integer userId) throws GroceryException;
}
