package com.infy.grocerysync.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.dto.NotesDTO;
import com.infy.grocerysync.dto.request.AddNotesRequestDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.service.NotesService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/notes")
@CrossOrigin(origins="http://localhost:3000")
public class NotesController {

	
	private static final String IS_USER = "hasRole('USER')";
	@Autowired
	private NotesService noteService;
	
	
	@PostMapping("/addnote")
	@PreAuthorize(IS_USER)
	public ResponseEntity<NotesDTO> addNote(@Valid @RequestBody AddNotesRequestDTO note,@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
		
		
		return new ResponseEntity<NotesDTO>( noteService.addNote(note, user.getId()),HttpStatus.CREATED);
		
	}
	@GetMapping("/allnotes")
	@PreAuthorize(IS_USER)
	public ResponseEntity<List<NotesDTO>> getAllNotes(@RequestParam Integer shoppingListItemId,@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
		
		
		return new ResponseEntity<List<NotesDTO>>(noteService.getNotesByShoppingListItem(shoppingListItemId, user.getId()),HttpStatus.OK);
		
	}
	@PutMapping("/editnote")
	@PreAuthorize(IS_USER)
	public ResponseEntity<NotesDTO> editNote(@RequestParam Integer noteId,@RequestParam String note,@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
		
		
		return new ResponseEntity<NotesDTO>(noteService.editNote(noteId,note, user.getId()),HttpStatus.OK);
		
	}
	@DeleteMapping("/deletenote")
	@PreAuthorize(IS_USER)
	public ResponseEntity<?> deleteNoteByUserId(@RequestParam Integer noteId,@AuthenticationPrincipal GSUserDetails user) throws GroceryException{
		
		
		return new ResponseEntity<>(noteService.deleteNoteByUserId(noteId, user.getId()),HttpStatus.OK);
		
	}
	
	
}
