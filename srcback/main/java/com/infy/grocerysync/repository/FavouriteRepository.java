package com.infy.grocerysync.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.Favourite;

@Repository
public interface FavouriteRepository extends CrudRepository<Favourite,Integer>{
	Optional<Favourite> findByUserIdAndProductId(Integer userId,Integer productId);
	List<Favourite> findByUserId(Integer userId);
}
