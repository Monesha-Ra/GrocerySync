package com.infy.grocerysync.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.infy.grocerysync.dto.NotesDTO;
import com.infy.grocerysync.dto.request.AddNotesRequestDTO;
import com.infy.grocerysync.entity.Notes;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.entity.ShoppingListItem;
import com.infy.grocerysync.entity.ShoppingListItemLog;
import com.infy.grocerysync.entity.ShoppingListSharing;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.PermissionType;
import com.infy.grocerysync.model.ShoppingListLogType;
import com.infy.grocerysync.repository.NotesRepository;
import com.infy.grocerysync.repository.ShoppingListItemLogRepository;
import com.infy.grocerysync.repository.ShoppingListItemRepository;
import com.infy.grocerysync.repository.ShoppingListRepository;
import com.infy.grocerysync.repository.ShoppingListSharingRepository;
import com.infy.grocerysync.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class NotesServiceImpl implements NotesService {

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private ShoppingListItemRepository shoppingListItemRepo;

	@Autowired
	private ShoppingListSharingRepository shoppingListSharingRepo;

	@Autowired
	private NotesRepository notesRepo;

	@Autowired
	private ShoppingListItemLogRepository shoppingListItemLogRepo;

	@Autowired
	private ShoppingListRepository shoppingListRepo;

	private ModelMapper mapper = new ModelMapper();
	
	private void createLog(User user ,ShoppingListItem shoppingListItem,ShoppingListLogType action) {
		ShoppingListItemLog log=new ShoppingListItemLog();
		log.setUser(user);
		log.setAction(action);
		log.setShoppingListItem(shoppingListItem);
		log.setRecurring_list_log(shoppingListItem.getShoppingList().getIsRecurring());
		shoppingListItemLogRepo.save(log);
		
	}

	public NotesDTO addNote(AddNotesRequestDTO notes, Integer userId) throws GroceryException {

		ShoppingListItem item=shoppingListItemRepo.findById(notes.getShoppingListItem().getId()).orElseThrow(()->new GroceryException("SERVICE.SHOPPINGLIST.ITEM_NOT_FOUND",HttpStatus.NOT_FOUND));

		ShoppingList list = shoppingListRepo.findById(item.getShoppingList().getId()).orElseThrow(()->new GroceryException("SERVICE.SHOPPINGLIST.LIST_NOT_FOUND",HttpStatus.NOT_FOUND));

		boolean isOwner = list.getUser().getId().equals(userId);
		if (!isOwner) {
			ShoppingListSharing share = shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(list.getId(), userId)
					.orElseThrow(()->new GroceryException("SERVICE.SHOPPINGLISTSHARING.SHARED_NOT_AVAILABLE",HttpStatus.NOT_FOUND));
			if (!share.getPermission().equals(PermissionType.UPDATE)) {
				throw new GroceryException("SERVICE.NOTES.ADD_PERMISSION_REQUIRED",HttpStatus.FORBIDDEN);

			}
		}

		User user = userRepo.findById(userId).orElseThrow(()->new GroceryException("SERVICE.USER.NOT_FOUND",HttpStatus.NOT_FOUND));
		Notes note = new Notes();
		note.setNote(notes.getNote());
		note.setShoppingListItem(item);
		note.setUser(user);
		Notes noteEnt=notesRepo.save(note);
		NotesDTO notedto=mapper.map(noteEnt, NotesDTO.class);
		createLog(user,item,ShoppingListLogType.ADD_NOTE);

		return notedto;
	}

	@Override
	public List<NotesDTO> getNotesByShoppingListItem(Integer shoppingListItemId, Integer userId) throws GroceryException {

		ShoppingListItem listitem = shoppingListItemRepo.findById(shoppingListItemId).orElseThrow(()->new GroceryException("SERVICE.SHOPPINGLIST.ITEM_NOT_FOUND",HttpStatus.NOT_FOUND));
		ShoppingList list = listitem.getShoppingList();

		boolean allowed = false;
		allowed = shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(list.getId(), userId).isPresent();

		if (!allowed) {

		}
		return notesRepo.findByShoppingListItemId(shoppingListItemId).stream().map(note -> {

			NotesDTO notedto = mapper.map(note, NotesDTO.class);
			return notedto;
		}).toList();

	}

	@Override
	@Transactional
	public boolean deleteNoteByUserId(Integer noteId, Integer userId) throws GroceryException {
		Notes note = notesRepo.findById(noteId).orElseThrow(()->new GroceryException("SERVICE.NOTES.NOT_FOUND",HttpStatus.NOT_FOUND));

		ShoppingListItem item = note.getShoppingListItem();
		ShoppingList list = item.getShoppingList();

		boolean allowed = false;
		if (note.getUser().getId().equals(userId)) {
			allowed = true;
		}
		if(!allowed) {
		ShoppingListSharing share = shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(list.getId(), userId)
				.orElseThrow(()->new GroceryException("SERVICE.SHOPPINGLISTSHARING.SHARED_NOT_AVAILABLE",HttpStatus.NOT_FOUND));

		if (!share.getPermission().equals(PermissionType.UPDATE)) {
			throw new GroceryException("SERVICE.NOTES.DELETE_PERMISSION_REQUIRED",HttpStatus.FORBIDDEN);

		}
		}
		User user = userRepo.findById(userId).orElseThrow(()->new GroceryException("SERVICE.USER.NOT_FOUND",HttpStatus.NOT_FOUND));
		createLog(user,item,ShoppingListLogType.DELETE_NOTE);

		
		
		notesRepo.delete(note);
		return true;

	}
	
	public NotesDTO editNote(Integer noteId,String editnote,Integer userId) throws GroceryException {
		Notes note=notesRepo.findById(noteId).orElseThrow(()->new GroceryException("SERVICE.NOTES.NOT_FOUND",HttpStatus.NOT_FOUND));
		ShoppingListItem item=note.getShoppingListItem();
		ShoppingList list=item.getShoppingList();
		boolean isOwner=list.getUser().getId().equals(userId);
		
		if (!isOwner) {
			ShoppingListSharing share=shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(list.getId(), userId).orElseThrow(
					()->new GroceryException("SERVICE.SHOPPINGLISTSHARING.SHARED_NOT_AVAILABLE",HttpStatus.NOT_FOUND));
			
			if(!share.getPermission().equals(PermissionType.UPDATE)) {
				throw new GroceryException("SERVICE.NOTES.EDIT_PERMISSION_REQUIRED",HttpStatus.FORBIDDEN);
			}
		}
		note.setNote(editnote);
		Notes saved=notesRepo.save(note);
		User user = userRepo.findById(userId).orElseThrow(()->new GroceryException("SERVICE.USER.NOT_FOUND",HttpStatus.NOT_FOUND));

		createLog(user,item,ShoppingListLogType.EDIT_NOTE);

		return mapper.map(saved, NotesDTO.class);
		
	}
}
