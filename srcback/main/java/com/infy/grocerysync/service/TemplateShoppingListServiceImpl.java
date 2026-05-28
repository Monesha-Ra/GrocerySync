package com.infy.grocerysync.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.ProductDTO;
import com.infy.grocerysync.dto.ShoppingListDTO;
import com.infy.grocerysync.dto.TemplateShoppingListDTO;
import com.infy.grocerysync.dto.TemplateShoppingListItemDTO;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.ShoppingList;
import com.infy.grocerysync.entity.ShoppingListItem;
import com.infy.grocerysync.entity.TemplateShoppingList;
import com.infy.grocerysync.entity.TemplateShoppingListItem;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.ProductRepository;
import com.infy.grocerysync.repository.ShoppingListItemRepository;
import com.infy.grocerysync.repository.ShoppingListRepository;
import com.infy.grocerysync.repository.TemplateShoppingListItemRepository;
import com.infy.grocerysync.repository.TemplateShoppingListRepository;
import com.infy.grocerysync.repository.UserRepository;

import jakarta.transaction.Transactional;
@Service
@Transactional
public class TemplateShoppingListServiceImpl
implements TemplateShoppingListService {

   @Autowired
   private TemplateShoppingListRepository templateRepo;

   @Autowired
   private TemplateShoppingListItemRepository templateItemRepo;

   @Autowired
   private ProductRepository productRepo;

   @Autowired
   private UserRepository userRepo;

   @Autowired
   private ShoppingListRepository shoppingListRepo;

   @Autowired
   private ShoppingListItemRepository shoppingListItemRepo;

   private ModelMapper mapper = new ModelMapper();

   @Override
   public List<TemplateShoppingListDTO>
   getUserTemplates(Integer userId)
           throws GroceryException {

       if(!userRepo.existsById(userId)) {
           throw new GroceryException("User not found");
       }

       return templateRepo.findByUserId(userId)
               .stream()
               .map(template -> {

                   TemplateShoppingListDTO dto =
                           new TemplateShoppingListDTO();

                   dto.setId(template.getId());

                   dto.setName(template.getName());

                   dto.setTag(template.getTag());

                   dto.setCreatedAt(
                           template.getCreatedAt());

                   List<TemplateShoppingListItemDTO>
                           itemDtos =
                           template
                           .getTemplateShoppingListItems()
                           .stream()
                           .map(item -> {

                               TemplateShoppingListItemDTO
                                       itemDto =
                                       new TemplateShoppingListItemDTO();

                               itemDto.setId(item.getId());

                               itemDto.setQuantity(
                                       item.getQuantity());

                               itemDto
                               .setNotificationThreshold(
                                       item.getNotificationThreshold());

                               ProductDTO productDTO =
                                       new ProductDTO();

                               productDTO.setId(
                                       item.getProduct().getId());

                               productDTO.setName(
                                       item.getProduct().getName());

                               itemDto.setProduct(productDTO);

                               return itemDto;

                           }).collect(Collectors.toList());

                   dto.setTemplateShoppingListItems(
                           itemDtos);

                   return dto;

               }).collect(Collectors.toList());
   }

   @Override
   public TemplateShoppingListDTO
   createTemplate(
           TemplateShoppingListDTO request,
           Integer userId
   ) throws GroceryException {

       User user =
               userRepo.findById(userId)
               .orElseThrow(() ->
                       new GroceryException(
                               "User not found"));

       TemplateShoppingList template =
               new TemplateShoppingList();

       template.setName(request.getName());

       template.setTag(request.getTag());

       template.setUser(user);

       TemplateShoppingList savedTemplate =
               templateRepo.save(template);

       return mapper.map(
               savedTemplate,
               TemplateShoppingListDTO.class);
   }

   @Override
   public TemplateShoppingListDTO
   getTemplateById(
           Integer templateId,
           Integer userId
   ) throws GroceryException {

       TemplateShoppingList template =
               templateRepo
               .findByIdAndUserId(
                       templateId,
                       userId)
               .orElseThrow(() ->
                       new GroceryException(
                               "Template not found"));

       return mapper.map(
               template,
               TemplateShoppingListDTO.class);
   }

   @Override
   public TemplateShoppingListItemDTO
   addItemToTemplate(
           Integer templateId,
           Integer productId,
           Integer userId
   ) throws GroceryException {

       TemplateShoppingList template =
               templateRepo
               .findByIdAndUserId(
                       templateId,
                       userId)
               .orElseThrow(() ->
                       new GroceryException(
                               "Template not found"));

       Product product =
               productRepo.findById(productId)
               .orElseThrow(() ->
                       new GroceryException(
                               "Product not found"));

       TemplateShoppingListItem item =
               templateItemRepo
               .findByTemplateShoppingListIdAndProductId(
                       templateId,
                       productId)
               .orElse(null);

       if(item != null) {

           item.setQuantity(
                   item.getQuantity() + 1);

       } else {

           item = new TemplateShoppingListItem();

           item.setTemplateShoppingList(template);

           item.setProduct(product);

           item.setQuantity(1);

           item.setNotificationThreshold(0.0);
       }

       TemplateShoppingListItem savedItem =
               templateItemRepo.save(item);

       return mapper.map(
               savedItem,
               TemplateShoppingListItemDTO.class);
   }

   @Override
   public TemplateShoppingListItemDTO
   updateQuantity(
           Integer templateItemId,
           Integer quantity,
           Integer userId
   ) throws GroceryException {

       TemplateShoppingListItem item =
               templateItemRepo.findById(templateItemId)
               .orElseThrow(() ->
                       new GroceryException(
                               "Template item not found"));

       if(!item.getTemplateShoppingList()
               .getUser()
               .getId()
               .equals(userId)) {

           throw new GroceryException(
                   "Access denied");
       }

       if(quantity <= 0) {

           templateItemRepo.delete(item);

           return null;
       }

       item.setQuantity(quantity);

       TemplateShoppingListItem updatedItem =
               templateItemRepo.save(item);

       return mapper.map(
               updatedItem,
               TemplateShoppingListItemDTO.class);
   }

   @Override
   public void removeItem(
           Integer templateItemId,
           Integer userId
   ) throws GroceryException {

       TemplateShoppingListItem item =
               templateItemRepo.findById(templateItemId)
               .orElseThrow(() ->
                       new GroceryException(
                               "Template item not found"));

       if(!item.getTemplateShoppingList()
               .getUser()
               .getId()
               .equals(userId)) {

           throw new GroceryException(
                   "Access denied");
       }

       templateItemRepo.delete(item);
   }

   @Override
   public void deleteTemplate(
           Integer templateId,
           Integer userId
   ) throws GroceryException {

       TemplateShoppingList template =
               templateRepo
               .findByIdAndUserId(
                       templateId,
                       userId)
               .orElseThrow(() ->
                       new GroceryException(
                               "Template not found"));

       templateItemRepo
       .deleteByTemplateShoppingListId(templateId);

       templateRepo.delete(template);
   }

   @Override
   public ShoppingListDTO
   useTemplate(
           Integer templateId,
           String templateName,
           Integer userId
   ) throws GroceryException {

       TemplateShoppingList template =
               templateRepo
               .findByIdAndUserId(
                       templateId,
                       userId)
               .orElseThrow(() ->
                       new GroceryException(
                               "Template not found"));

       User user =
               userRepo.findById(userId)
               .orElseThrow(() ->
                       new GroceryException(
                               "User not found"));

       ShoppingList shoppingList =
               new ShoppingList();

       shoppingList.setName(templateName);

       shoppingList.setTag(template.getTag());

       shoppingList.setUser(user);

       ShoppingList savedList =
               shoppingListRepo.save(shoppingList);

       for(TemplateShoppingListItem templateItem
               : template.getTemplateShoppingListItems()) {

           ShoppingListItem item =
                   new ShoppingListItem();

           item.setShoppingList(savedList);

           item.setProduct(
                   templateItem.getProduct());

           item.setQuantity(
                   templateItem.getQuantity());

           item.setNotificationThreshold(
                   templateItem
                   .getNotificationThreshold());

           shoppingListItemRepo.save(item);
       }

       ShoppingListDTO dto =
               new ShoppingListDTO();

       dto.setId(savedList.getId());

       dto.setName(savedList.getName());

       dto.setTag(savedList.getTag());

       dto.setCreatedAt(
               savedList.getCreatedAt());

       dto.setShoppingListItems(
               Collections.emptyList());

       return dto;
   }
}