package com.infy.grocerysync.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.TemplateShoppingListItem;

import jakarta.transaction.Transactional;
@Repository
public interface TemplateShoppingListItemRepository
extends CrudRepository<TemplateShoppingListItem, Integer>{

   List<TemplateShoppingListItem>
   findByTemplateShoppingListId(Integer templateListId);

   Optional<TemplateShoppingListItem>
   findByTemplateShoppingListIdAndProductId(
           Integer templateListId,
           Integer productId
   );

   @Transactional
   @Modifying
   @Query("""
           DELETE FROM TemplateShoppingListItem i
           WHERE i.templateShoppingList.id = :templateListId
           """)
   void deleteByTemplateShoppingListId(
           @Param("templateListId")
           Integer templateListId
   );
}