package com.infy.grocerysync.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.TemplateShoppingList;
@Repository
public interface TemplateShoppingListRepository
extends CrudRepository<TemplateShoppingList, Integer>{

   List<TemplateShoppingList>
   findByUserId(Integer userId);

   Optional<TemplateShoppingList>
   findByIdAndUserId(
           Integer templateId,
           Integer userId
   );
}