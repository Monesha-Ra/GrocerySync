package com.infy.grocerysync.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.ProductDTO;
import com.infy.grocerysync.dto.RecurringListDTO;
import com.infy.grocerysync.dto.ShoppingListDTO;
import com.infy.grocerysync.dto.ShoppingListItemDTO;
import com.infy.grocerysync.dto.ShoppingListItemLogDTO;
import com.infy.grocerysync.dto.TagDTO;
import com.infy.grocerysync.dto.UserDTO;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.Promotion;
import com.infy.grocerysync.entity.RecurringListHistory;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.entity.ShoppingListItem;
import com.infy.grocerysync.entity.ShoppingListItemLog;
import com.infy.grocerysync.entity.ShoppingListSharing;
import com.infy.grocerysync.entity.TemplateShoppingList;
import com.infy.grocerysync.entity.TemplateShoppingListItem;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.RecurringType;
import com.infy.grocerysync.model.ShoppingListLogType;
import com.infy.grocerysync.repository.FavouriteRepository;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.repository.NotificationRepository;
import com.infy.grocerysync.repository.ProductRepository;
import com.infy.grocerysync.repository.RecurringListHistoryRepository;
import com.infy.grocerysync.repository.ShoppingListItemLogRepository;
import com.infy.grocerysync.repository.ShoppingListItemRepository;
import com.infy.grocerysync.repository.ShoppingListRepository;
import com.infy.grocerysync.repository.ShoppingListSharingRepository;
import com.infy.grocerysync.repository.TemplateShoppingListItemRepository;
import com.infy.grocerysync.repository.TemplateShoppingListRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.utility.NotificationBuilder;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ShoppingListServiceImpl implements ShoppingListService {

	@Autowired
	private ShoppingListRepository listRepo;

	@Autowired
	private ShoppingListItemRepository itemRepo;

	@Autowired
	private UserRepository userRepo;

	private ModelMapper mapper = new ModelMapper();
	@Autowired
	private ProductRepository prodRepo;

	@Autowired
	private FavouriteRepository favRepo;
	
	@Autowired
	private InventoryItemRepository inventoryItemRepository;
	
	@Autowired
	private NotificationRepository notificationRepository;
	
	@Autowired 
	private ShoppingListItemLogRepository shoppingListItemLogRepository;
	
	@Autowired 
	private ShoppingListSharingRepository shoppingListSharingRepo;
	
	@Autowired 
	private TemplateShoppingListRepository templateShoppingListRepository;
	
	@Autowired 
	private TemplateShoppingListItemRepository templateShoppingListItemRepository ;
	
	@Autowired 
	private NotificationService notificationService;
	
	@Autowired
	private ShoppingListPermissionService shoppingListPermissionService;
	
	@Autowired
	private RecurringListHistoryRepository historyRepository;
	
	
	private void createLog(User user ,ShoppingListItem shoppingListItem,ShoppingListLogType action) {
		ShoppingListItemLog log=new ShoppingListItemLog();
		log.setUser(user);
		log.setAction(action);
		log.setShoppingListItem(shoppingListItem);
		log.setRecurring_list_log(shoppingListItem.getShoppingList().getIsRecurring());
		shoppingListItemLogRepository.save(log);
		
	}
	@Override
	@Transactional
	public List<ShoppingListDTO> getUserLists(Integer userId) throws GroceryException {

		if (!userRepo.existsById(userId)) {
			throw new GroceryException("User not found");
		}

		return listRepo.findByUserId(userId).stream().map(list -> {
			ShoppingListDTO dto = new ShoppingListDTO();
			dto.setId(list.getId());
			dto.setName(list.getName());
			dto.setTag(list.getTag());
			dto.setUser(null);
			dto.setShoppingListItems(Collections.emptyList());
			dto.setCreatedAt(list.getCreatedAt());
			dto.setRecurring(list.getIsRecurring());
			List<ShoppingListItemDTO> itemDtos = list.getShoppingListItems().stream().map(item -> {
				ShoppingListItemDTO itemDto = new ShoppingListItemDTO();
				itemDto.setId(item.getId());
				itemDto.setQuantity(item.getQuantity());

				if (item.getProduct() != null) {
					ProductDTO productDto = new ProductDTO();
					productDto.setId(item.getProduct().getId());
					productDto.setName(item.getProduct().getName());
					itemDto.setProduct(productDto);
				}
				return itemDto;
			}).collect(Collectors.toList());
			dto.setShoppingListItems(itemDtos);
			return dto;
		}).collect(Collectors.toList());

	}

	@Override
	public ShoppingListDTO getShoppingListById(Integer shoppinglistId) throws GroceryException {

		if (!listRepo.existsById(shoppinglistId)) {
			throw new GroceryException("Shopping list not found with id:" + shoppinglistId);
		}

		return mapper.map(listRepo.findById(shoppinglistId),ShoppingListDTO.class ); 

			
	}
	
	@Override
	public ShoppingList useTemplate(
	       Integer templateId,
	       String shoppingListName,
	       Integer userId
	) throws GroceryException {

	   TemplateShoppingList template =
	           templateShoppingListRepository
	                   .findById(templateId)
	                   .orElseThrow(() ->
	                           new GroceryException("Template not found"));

	   User user = userRepo
	           .findById(userId)
	           .orElseThrow(() ->
	                   new GroceryException("User not found"));

	   ShoppingList shoppingList = new ShoppingList();

	   shoppingList.setName(shoppingListName);

	   shoppingList.setUser(user);
	   shoppingList.setIsRecurring(false);
	   shoppingList = listRepo.save(shoppingList);

	   List<TemplateShoppingListItem> templateItems =
	           templateShoppingListItemRepository
	                   .findByTemplateShoppingListId(templateId);

	   List<ShoppingListItem> shoppingItems = new ArrayList<>();

	   for (TemplateShoppingListItem item : templateItems) {

	       ShoppingListItem sli = new ShoppingListItem();

	       sli.setShoppingList(shoppingList);

	       sli.setProduct(item.getProduct());

	       sli.setQuantity(item.getQuantity());

	       shoppingItems.add(sli);
	   }

	   itemRepo.saveAll(shoppingItems);

	   return shoppingList;
	}




	@Override
	public ShoppingListItemDTO updateQuantity(Integer productId, int quantity,Integer userId) throws GroceryException {

		ShoppingListItem item = itemRepo.findById(productId)
				.orElseThrow(() -> new GroceryException("Product not found in shopping list"));

		
		shoppingListPermissionService.validatePermissionAccess(item.getShoppingList().getId(), userId);
		int newQuantity = quantity;

		if (newQuantity <= 0) {
			itemRepo.delete(item);
			return null;
		}

		item.setQuantity(newQuantity);

		ShoppingListItem updatedItem = itemRepo.save(item);
		User user=userRepo.findById(userId).orElseThrow();
		ShoppingListItemDTO dto = new ShoppingListItemDTO();
		dto.setId(updatedItem.getId());

		if (updatedItem.getProduct() != null) {
			ProductDTO productDto = new ProductDTO();
			productDto.setId(updatedItem.getProduct().getId());
			productDto.setName(updatedItem.getProduct().getName());

			dto.setProduct(productDto);
		}

		dto.setQuantity(updatedItem.getQuantity());

		dto.setNotificationThreshold(updatedItem.getNotificationThreshold());

		createLog(user,updatedItem,ShoppingListLogType.UPDATE);
		return dto;
	}

	@Override
	@Transactional
	public void removeItem(Integer productId,Integer userId) throws GroceryException {

		ShoppingListItem item = itemRepo.findById(productId)
				.orElseThrow(() -> new GroceryException("SERVICE.SHOPPINGLIST.ITEM_NOT_FOUND"));
		shoppingListPermissionService.validatePermissionAccess(item.getShoppingList().getId(), userId);
		//User user=userRepo.findById(userId).orElseThrow();
		
		//createLog(user,item,ShoppingListLogType.DELETE);
		shoppingListItemLogRepository.deleteByShoppingListItemId(item.getId());
		itemRepo.delete(item);

	}

	@Override
	public ShoppingListDTO createList(ShoppingListDTO request, Integer userId) throws GroceryException {

		User user = userRepo.findById(userId).orElseThrow(() -> new GroceryException("User not found"));

		ShoppingList shoppingList = new ShoppingList();

		shoppingList.setName(request.getName());
		shoppingList.setUser(user);
		shoppingList.setCreatedAt(LocalDateTime.now());
		shoppingList.setIsRecurring(false);

		ShoppingList savedList = listRepo.save(shoppingList);

		ShoppingListDTO dto = new ShoppingListDTO();
		dto.setId(savedList.getId());
		dto.setName(savedList.getName());
		dto.setTag(savedList.getTag());
		dto.setCreatedAt(savedList.getCreatedAt());

		return dto;

	}

	@Override
	@Transactional
	public void deleteList(Integer shoppingListId) throws GroceryException {

		ShoppingList list = listRepo.findById(shoppingListId)
				.orElseThrow(() -> new GroceryException("Shopping list not found"));

		itemRepo.deleteByShoppingListId(shoppingListId);

		listRepo.deleteById(shoppingListId);

	}

	@Override
	public ShoppingListItemDTO addItemToList(Integer listId, Integer productId, Integer userId)
			throws GroceryException {

		shoppingListPermissionService.validatePermissionAccess(listId, userId);
		ShoppingList shoppingList = listRepo.findById(listId)
				.orElseThrow(() -> new GroceryException("Shopping list not found for user with id: " + listId));

		Product product = prodRepo.findById(productId)
				.orElseThrow(() -> new GroceryException("Product not found with id: " + productId));

		ShoppingListItem item = itemRepo
				.findByShoppingListIdAndProductId(listId, productId).orElse(null);
		//ShoppingListSharing share=shoppingListSharingRepo.findByShoppingList_IdAndUser_Id(listId,userId).orElseThrow();
		if (item != null) {
			item.setQuantity(item.getQuantity() + 1);
		} else {
			item = new ShoppingListItem();
			item.setShoppingList(shoppingList);
			item.setProduct(product);
			item.setQuantity(1);

			item.setNotificationThreshold(0.0);
		}

		ShoppingListItem savedItem = itemRepo.save(item);
		User user=userRepo.findById(userId).orElseThrow();
		ProductDTO productDTO = new ProductDTO();
		productDTO.setId(savedItem.getProduct().getId());
		productDTO.setName(savedItem.getProduct().getName());
		productDTO.setDescription(savedItem.getProduct().getDescription());
		productDTO.setSubCategory(savedItem.getProduct().getSubCategory());
		productDTO.setNutritionInformation(savedItem.getProduct().getNutritionInformation());
		productDTO.setAllergenWarnings(savedItem.getProduct().getAllergenWarnings());
		productDTO.setIngredientsList(savedItem.getProduct().getIngredientsList());
		productDTO.setBrand(savedItem.getProduct().getBrand());
		productDTO.setCategory(savedItem.getProduct().getCategory()); // if exists
		// productDTO.setDietaryTags(savedItem.getProduct().getDietaryTags());
		List<TagDTO> tags = product.getTags().stream().map(tag -> {
			TagDTO t = new TagDTO();
			t.setId(tag.getId());
			t.setName(tag.getName());
			t.setCreatedAt(tag.getCreatedAt());
			return t;
		}).collect(Collectors.toList());
		productDTO.setTags(tags);
		// Map ShoppingList to ShoppingListDTO
		ShoppingListDTO shoppingListDTO = new ShoppingListDTO();
		shoppingListDTO.setId(savedItem.getShoppingList().getId());
		shoppingListDTO.setName(savedItem.getShoppingList().getName());
		shoppingListDTO.setTag(savedItem.getShoppingList().getTag());
		shoppingListDTO.setCreatedAt(savedItem.getShoppingList().getCreatedAt());

		// Map ShoppingListItem to ShoppingListItemDTO
		ShoppingListItemDTO dto = new ShoppingListItemDTO();
		dto.setId(savedItem.getId());
		dto.setProduct(productDTO);
		dto.setQuantity(savedItem.getQuantity());
		//dto.setShoppingList(shoppingListDTO);

		dto.setNotificationThreshold(savedItem.getNotificationThreshold());
		createLog(user,savedItem,ShoppingListLogType.ADD);
		return dto;

	}

	@Override
	public void setNotificationThreshold(Integer shoppingListItemId, Double notificationThreshold)
			throws GroceryException {
		ShoppingListItem shoppingListItem = itemRepo.findById(shoppingListItemId)
				.orElseThrow(() -> new GroceryException("SERVICE.SHOPPING_LIST_ITEM.NOT_FOUND", HttpStatus.NOT_FOUND));
		
		shoppingListItem.setNotificationThreshold(notificationThreshold);

		List<InventoryItem> items = inventoryItemRepository.findByProductId(shoppingListItem.getProduct().getId());
		
		for(InventoryItem item:items) {
			Promotion promotion = item.getPromotion();
			if(promotion == null) continue;
			if(promotion.getPercentage() >= notificationThreshold) {
				Notification notification = NotificationBuilder.buildPromotionNotification(promotion, item, shoppingListItem.getShoppingList().getUser());
				notificationRepository.save(notification);
			}else {
				notificationRepository.deleteAllByInventoryItemId(item.getId());
			}
		}

	}
	
	public List<ShoppingListItemLogDTO> getShoppingListLogs(Integer shoppingListId,Integer userId) throws GroceryException{
		ShoppingList shoppingList=listRepo.findById(shoppingListId).orElseThrow(()->new GroceryException("Shopping list not found"));
		if (!shoppingList.getUser().getId().equals(userId)) {
			throw new GroceryException("Only owner can view logs");
		}
		
		List<ShoppingListItemLog> logs=shoppingListItemLogRepository.findByShoppingListItem_ShoppingList_IdOrderByCreatedAtDescId(shoppingListId);
		return logs.stream().map(log->{
			ShoppingListItemLogDTO dto=mapper.map(log,ShoppingListItemLogDTO.class);
			User user=log.getUser();
			UserDTO userdto=mapper.map(user, UserDTO.class);
			dto.setUser(userdto);
			ShoppingListItem item=log.getShoppingListItem();
			ShoppingListItemDTO itemdto=mapper.map(item, ShoppingListItemDTO.class);
			itemdto.setProduct(mapper.map(item.getProduct(), ProductDTO.class));
			dto.setShoppingListItem(itemdto);
			return dto;
		}).toList();
		
	}
	
	@Override
	public ShoppingListDTO markAsRecurring(
	       Integer shoppingListId,
	       RecurringListDTO dto,
	       Integer userId
	) throws GroceryException {

	   ShoppingList shoppingList = listRepo
	           .findById(shoppingListId)
	           .orElseThrow(() ->
	                   new GroceryException("Shopping list not found"));

	   if (!shoppingList.getUser().getId().equals(userId)) {
	       throw new GroceryException("Unauthorized access");
	   }
	   
	   
	   RecurringListHistory history = new RecurringListHistory();

	   history.setShoppingList(shoppingList);

	   history.setRecurringTypeOld(
	          shoppingList.getRecurringType() != null
	                  ? shoppingList.getRecurringType().name()
	                  : null
	   );

	   history.setRecurringCountOld(
	          shoppingList.getRecurringFrequency()
	   );

	   history.setIsRecurringOld(
	          shoppingList.getIsRecurring()
	   );
	   

	   shoppingList.setIsRecurring(true);

	   shoppingList.setRecurringType(dto.getRecurringType());

	   shoppingList.setRecurringFrequency(dto.getRecurringFrequency());

	   listRepo.save(shoppingList);
	   
	   historyRepository.save(history);

	   // CREATE NOTIFICATIONS
	   notificationService.createRecurringNotifications(shoppingList);

	   return mapper.map(shoppingList, ShoppingListDTO.class);
	}
	@Override
    public void removeRecurring(Integer listId) {

       ShoppingList list = listRepo.findById(listId)
               .orElseThrow(() -> new RuntimeException("List not found"));

       list.setIsRecurring(false);

       list.setRecurringType(null);

       list.setRecurringFrequency(null);

       listRepo.save(list);
       
       notificationRepository.deleteById(listId);
    }
    




	
	
	
	

}
