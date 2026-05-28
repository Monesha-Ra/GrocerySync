package com.infy.grocerysync.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.PantryItems;

@Repository
public interface PantryRepository extends CrudRepository<PantryItems, Integer>{
	List<PantryItems> findByUserId(Integer userId);
	Optional<PantryItems> findByUserIdAndProductId(Integer userId, Integer productId);
}
