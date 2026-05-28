package com.infy.grocerysync.repository;

import java.util.List;


import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.Notes;


@Repository
public interface NotesRepository extends CrudRepository<Notes,Integer> {

	Optional<Notes> findByShoppingListItemIdAndUserId(Integer shoppingListItemId,Integer userId);
	List<Notes> findByShoppingListItemId(Integer shoppingListItemId);
}
