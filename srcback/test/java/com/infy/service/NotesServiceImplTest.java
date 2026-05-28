package com.infy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import com.infy.grocerysync.repository.NotesRepository;
import com.infy.grocerysync.repository.ShoppingListItemLogRepository;
import com.infy.grocerysync.repository.ShoppingListItemRepository;
import com.infy.grocerysync.repository.ShoppingListRepository;
import com.infy.grocerysync.repository.ShoppingListSharingRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.service.NotesServiceImpl;

@ExtendWith(MockitoExtension.class)
class NotesServiceImplTest {
	@InjectMocks
	private NotesServiceImpl notesService;

	@Mock
	private UserRepository userRepo;

	@Mock
	private ShoppingListItemRepository shoppingListItemRepo;

	@Mock
	private ShoppingListSharingRepository shoppingListSharingRepo;

	@Mock
	private NotesRepository notesRepo;

	@Mock
	private ShoppingListItemLogRepository shoppingListItemLogRepo;

	@Mock
	private ShoppingListRepository shoppingListRepo;
	private User user;
	private ShoppingList shoppingList;
	private ShoppingListItem item;
	private Notes note;

	@BeforeEach
	void setup() {

		user = new User();
		user.setId(1);
		shoppingList = new ShoppingList();
		shoppingList.setId(1);
		shoppingList.setUser(user);
		item = new ShoppingListItem();
		item.setId(1);
		item.setShoppingList(shoppingList);
		note = new Notes();
		note.setId(1);
		note.setUser(user);
		note.setShoppingListItem(item);
		note.setNote("note");
	}

	@Test
	void addNote_success() throws GroceryException {

		AddNotesRequestDTO dto = new AddNotesRequestDTO();
		dto.setNote("hello");
		dto.setShoppingListItem(item);

		when(shoppingListItemRepo.findById(1)).thenReturn(Optional.of(item));

		when(shoppingListRepo.findById(1)).thenReturn(Optional.of(shoppingList));
		when(userRepo.findById(1)).thenReturn(Optional.of(user));
		when(notesRepo.save(any())).thenReturn(note);
		NotesDTO result = notesService.addNote(dto, 1);
		assertNotNull(result);
	}

	@Test
	void addNote_itemNotFound() throws GroceryException{

		AddNotesRequestDTO dto = new AddNotesRequestDTO();
		dto.setShoppingListItem(item);
		when(shoppingListItemRepo.findById(1)).thenReturn(Optional.empty());
		assertThrows(GroceryException.class, () -> notesService.addNote(dto, 1));
	}

	@Test
	void addNote_noUpdatePermission()throws GroceryException {

		User sharedUser = new User();
		sharedUser.setId(99);
		ShoppingListSharing sharing = new ShoppingListSharing();
		sharing.setPermission(PermissionType.READ);
		AddNotesRequestDTO dto = new AddNotesRequestDTO();
		dto.setShoppingListItem(item);
		when(shoppingListItemRepo.findById(1)).thenReturn(Optional.of(item));
		when(shoppingListRepo.findById(1)).thenReturn(Optional.of(shoppingList));
		when(shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(1, 2)).thenReturn(Optional.of(sharing));
		assertThrows(GroceryException.class, () -> notesService.addNote(dto, 2));
	}

	@Test
	void getNotes_success() throws GroceryException {

		when(shoppingListItemRepo.findById(1)).thenReturn(Optional.of(item));
		when(shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(1, 1))
				.thenReturn(Optional.of(new ShoppingListSharing()));
		when(notesRepo.findByShoppingListItemId(1)).thenReturn(List.of(note));
		List<NotesDTO> result = notesService.getNotesByShoppingListItem(1, 1);
		assertEquals(1, result.size());
	}

	@Test
	void getNotes_itemNotFound() throws GroceryException {

		when(shoppingListItemRepo.findById(1)).thenReturn(Optional.empty());
		assertThrows(GroceryException.class, () -> notesService.getNotesByShoppingListItem(1, 1));
	}

	@Test

	void deleteNoteByUserIdSuccessTest() throws Exception {

	    Integer noteId = 1;

	    Integer userId = 10;

	    User user = new User();

	    user.setId(userId);

	    ShoppingList list = new ShoppingList();

	    User owner = new User();

	    owner.setId(99);

	    list.setUser(owner);

	    ShoppingListItem item = new ShoppingListItem();

	    item.setShoppingList(list);

	    Notes note = new Notes();

	    note.setId(noteId);

	    note.setUser(user);

	    note.setShoppingListItem(item);

	    when(notesRepo.findById(noteId))

	            .thenReturn(Optional.of(note));

	    when(userRepo.findById(userId))

	            .thenReturn(Optional.of(user));

	    doNothing().when(notesRepo).delete(note);

	    notesService.deleteNoteByUserId(noteId, userId);

	    verify(notesRepo, times(1))

	            .delete(note);

	    verify(shoppingListItemLogRepo, times(1))

	            .save(any(ShoppingListItemLog.class));

	}
	@Test
	void deleteNote_notFound() throws GroceryException{

		when(notesRepo.findById(1)).thenReturn(Optional.empty());
		assertThrows(GroceryException.class, () -> notesService.deleteNoteByUserId(1, 1));
	}

	@Test
	void editNote_success() throws GroceryException {

		when(notesRepo.findById(1)).thenReturn(Optional.of(note));
		when(notesRepo.save(any())).thenReturn(note);
		when(userRepo.findById(1)).thenReturn(Optional.of(user));
		NotesDTO result = notesService.editNote(1, "updated", 1);
		assertNotNull(result);
	}

	@Test
	void editNote_noPermission() throws GroceryException{

		User other = new User();
		other.setId(2);
		ShoppingListSharing share = new ShoppingListSharing();
		share.setPermission(PermissionType.READ);
		//share.setUser(other);
		when(notesRepo.findById(1)).thenReturn(Optional.of(note));
		when(shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(1, other.getId())).thenReturn(Optional.of(share));
		assertThrows(GroceryException.class, () -> notesService.editNote(1, "edit", other.getId()));
	}
	@Test
	void editNote_note_NotFound()throws GroceryException {
		when(notesRepo.findById(1)).thenReturn(Optional.empty());
		assertThrows(GroceryException.class,()->notesService.editNote(1, "test", 1));
	}

	@Test
	void editNote_sharedAccessNotFound() {
		when(notesRepo.findById(1)).thenReturn(Optional.of(note));
		when(shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(1, 2)).thenReturn(Optional.empty());
		assertThrows(GroceryException.class,()->notesService.editNote(1, "test", 2));
	}
	
	@Test
	void editNote_userNotFound() {
		when (notesRepo.findById(1)).thenReturn(Optional.of(note));
		when(userRepo.findById(1)).thenReturn(Optional.empty());
		assertThrows(GroceryException.class,()->notesService.editNote(1, "test", 1));
		
	}
	@Test
	void deleteNote_noPermission() throws GroceryException{
		User owner = new User();
		owner.setId(1);
		User shareduser=new User();
		shareduser.setId(2);
		ShoppingList list=new ShoppingList();
		list.setId(1);
		list.setUser(owner);
		
		ShoppingListItem item=new ShoppingListItem();
		item.setShoppingList(list);
		
		Notes note=new Notes();
		note.setId(1);
		note.setShoppingListItem(item);
		note.setUser(owner);
		
		ShoppingListSharing share = new ShoppingListSharing();
		share.setPermission(PermissionType.READ);
		when(notesRepo.findById(1)).thenReturn(Optional.of(note));
		when(shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(1, 2)).thenReturn(Optional.of(share));
		
		GroceryException e=assertThrows(GroceryException.class, () -> notesService.deleteNoteByUserId(1, 2));
		assertEquals("SERVICE.NOTES.DELETE_PERMISSION_REQUIRED",e.getMessage());

	}
	
	
	
	@Test
	void deleteNote_userNotFound() {
		when(notesRepo.findById(1)).thenReturn(Optional.of(note));
		when(userRepo.findById(1)).thenReturn(Optional.empty());
		assertThrows(GroceryException.class,()->notesService.deleteNoteByUserId(1,1));
	}
	
	@Test
	void addNote_listNotFound() {
		AddNotesRequestDTO dto=new AddNotesRequestDTO();
		dto.setShoppingListItem(item);
		when (shoppingListItemRepo.findById(1)).thenReturn(Optional.of(item));
		when(shoppingListRepo.findById(1)).thenReturn(Optional.empty());
		assertThrows(GroceryException.class,()->notesService.addNote(dto, 1));
	}
	@Test
	void addNote_sharedNotFound() {
		AddNotesRequestDTO dto=new AddNotesRequestDTO();
		dto.setShoppingListItem(item);
		when (shoppingListItemRepo.findById(1)).thenReturn(Optional.of(item));
		when(shoppingListRepo.findById(1)).thenReturn(Optional.of(shoppingList));
		when(shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(1, 2)).thenReturn(Optional.empty());
		assertThrows(GroceryException.class,()->notesService.addNote(dto, 2));
	}
	
	@Test
	void addNote_userNotFound() {
		AddNotesRequestDTO dto=new AddNotesRequestDTO();
		dto.setShoppingListItem(item);
		when (shoppingListItemRepo.findById(1)).thenReturn(Optional.of(item));
		when(shoppingListRepo.findById(1)).thenReturn(Optional.of(shoppingList));
		when(userRepo.findById(1)).thenReturn(Optional.empty());
		assertThrows(GroceryException.class,()->notesService.addNote(dto, 1));
		
	}
	
	
	@Test
	void deleteNote_sharedNotAvailable() {
		user.setId(10);
		when(notesRepo.findById(1)).thenReturn(Optional.of(note));
		when(shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(1, 2)).thenReturn(Optional.empty());
		assertThrows(GroceryException.class,()->notesService.deleteNoteByUserId(1, 2));
	}
	
	
	
	
}
