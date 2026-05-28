package com.infy.grocerysync.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.dto.CreateShoppingListFromTemplateDTO;
import com.infy.grocerysync.dto.ShoppingListDTO;
import com.infy.grocerysync.dto.TemplateShoppingListDTO;
import com.infy.grocerysync.dto.TemplateShoppingListItemDTO;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.service.ShoppingListService;
import com.infy.grocerysync.service.TemplateShoppingListService;
@RestController
@RequestMapping("/template-shopping-lists")
public class TemplateShoppingListController {

   @Autowired
   private TemplateShoppingListService templateService;
   
   @Autowired
   private ShoppingListService shoppingListService;

   @GetMapping
   public ResponseEntity<List<TemplateShoppingListDTO>>
   getUserTemplates(
		   @AuthenticationPrincipal GSUserDetails user
   ) throws GroceryException {


       return new ResponseEntity<>(
               templateService.getUserTemplates(
                       user.getId()
               ),
               HttpStatus.OK
       );
   }

   @GetMapping("/{templateId}")
   public ResponseEntity<TemplateShoppingListDTO>
   getTemplateById(
           @PathVariable Integer templateId,
           @AuthenticationPrincipal GSUserDetails user
   ) throws GroceryException {

       return new ResponseEntity<>(
               templateService.getTemplateById(
                       templateId,
                       user.getId()
               ),
               HttpStatus.OK
       );
   }

   @PostMapping
   public ResponseEntity<TemplateShoppingListDTO>
   createTemplate(
           @RequestBody
           TemplateShoppingListDTO request,
           @AuthenticationPrincipal GSUserDetails user
   ) throws GroceryException {

       return new ResponseEntity<>(
               templateService.createTemplate(
                       request,
                       user.getId()
               ),
               HttpStatus.CREATED
       );
   }

   @PostMapping("/{templateId}/products/{productId}")
   public ResponseEntity<TemplateShoppingListItemDTO>
   addItemToTemplate(
           @PathVariable Integer templateId,
           @PathVariable Integer productId,
           @AuthenticationPrincipal GSUserDetails user
   ) throws GroceryException {

      
       return new ResponseEntity<>(
               templateService.addItemToTemplate(
                       templateId,
                       productId,
                       user.getId()
               ),
               HttpStatus.CREATED
       );
   }

   @PutMapping("/items/{templateItemId}")
   public ResponseEntity<TemplateShoppingListItemDTO>
   updateQuantity(
           @PathVariable Integer templateItemId,
           @RequestParam Integer quantity,
           @AuthenticationPrincipal GSUserDetails user
   ) throws GroceryException {

     
       return new ResponseEntity<>(
               templateService.updateQuantity(
                       templateItemId,
                       quantity,
                       user.getId()
               ),
               HttpStatus.OK
       );
   }

   @DeleteMapping("/items/{templateItemId}")
   public ResponseEntity<String>
   removeItem(
           @PathVariable Integer templateItemId,
           @AuthenticationPrincipal GSUserDetails user
   ) throws GroceryException {

       templateService.removeItem(
               templateItemId,
               user.getId()
       );

       return new ResponseEntity<>(
               "Item removed successfully",
               HttpStatus.OK
       );
   }

   @DeleteMapping("/{templateId}")
   public ResponseEntity<String>
   deleteTemplate(
           @PathVariable Integer templateId,
           @AuthenticationPrincipal GSUserDetails user
   ) throws GroceryException {

       templateService.deleteTemplate(
               templateId,
               user.getId()
       );

       return new ResponseEntity<>(
               "Template deleted successfully",
               HttpStatus.OK
       );
   }

   @PostMapping("/templates/{templateId}/use")
   @PreAuthorize("hasRole('USER')")
   public ResponseEntity<?> useTemplate(
          @PathVariable Integer templateId,
          @RequestParam String templateName,
          @AuthenticationPrincipal GSUserDetails user
   ) throws GroceryException {

      return ResponseEntity.ok(
              shoppingListService.useTemplate(
                      templateId,
                     templateName,
                      user.getId()
              )
      );
   }
}


